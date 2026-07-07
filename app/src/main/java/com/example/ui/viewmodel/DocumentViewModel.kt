package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiDocumentResponse
import com.example.data.db.AppDatabase
import com.example.data.db.DocumentEntity
import com.example.data.repository.DocumentProcessor
import com.example.data.repository.DocumentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

sealed interface ProcessingStatus {
    object Idle : ProcessingStatus
    data class Loading(val message: String) : ProcessingStatus
    data class Success(val documentId: Int) : ProcessingStatus
    data class Error(val message: String) : ProcessingStatus
}

enum class DocFilter {
    ALL, VALID, INVALID, PENDING_PAYMENT, PAID
}

class DocumentViewModel(
    application: Application,
    private val repository: DocumentRepository
) : AndroidViewModel(application) {

    private val processor = DocumentProcessor(application)

    // Filter states
    val searchQuery = MutableStateFlow("")
    val activeFilter = MutableStateFlow(DocFilter.ALL)

    // All documents flow
    val documents: StateFlow<List<DocumentEntity>> = repository.allDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered documents
    val filteredDocuments: StateFlow<List<DocumentEntity>> = combine(
        documents,
        searchQuery,
        activeFilter
    ) { docs, query, filter ->
        docs.filter { doc ->
            val matchesQuery = query.isEmpty() ||
                    doc.documentType.contains(query, ignoreCase = true) ||
                    (doc.fullName?.contains(query, ignoreCase = true) ?: false) ||
                    (doc.idNumber?.contains(query, ignoreCase = true) ?: false) ||
                    (doc.consumerNumber?.contains(query, ignoreCase = true) ?: false)

            val matchesFilter = when (filter) {
                DocFilter.ALL -> true
                DocFilter.VALID -> doc.isValid
                DocFilter.INVALID -> !doc.isValid
                DocFilter.PENDING_PAYMENT -> doc.isValid && doc.paymentStatus == "PENDING"
                DocFilter.PAID -> doc.paymentStatus == "PAID"
            }

            matchesQuery && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Processing states
    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    // Active selected document
    private val _selectedDocument = MutableStateFlow<DocumentEntity?>(null)
    val selectedDocument: StateFlow<DocumentEntity?> = _selectedDocument

    // Financial calculations
    val totalEarnings: StateFlow<Double> = documents.map { docs ->
        docs.filter { it.paymentStatus == "PAID" }.sumOf { it.serviceFee }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalPending: StateFlow<Double> = documents.map { docs ->
        docs.filter { it.paymentStatus == "PENDING" }.sumOf { it.serviceFee }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalUtilityBillsPaid: StateFlow<Double> = documents.map { docs ->
        docs.filter { it.isUtilityBill && it.paymentStatus == "PAID" }
            .sumOf { it.billAmount ?: 0.0 }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun selectDocument(document: DocumentEntity?) {
        _selectedDocument.value = document
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    /**
     * Process an image of a document
     */
    fun processDocument(uri: Uri) {
        viewModelScope.launch {
            _isProcessing.value = true
            _errorMessage.value = null
            
            try {
                val savedPath = processor.saveImageToInternalStorage(uri)
                val result = processor.processDocument(uri)

                val entity = DocumentEntity(
                    documentType = result.documentType,
                    isValid = result.isValid,
                    reasonIfInvalid = result.reasonIfInvalid,
                    fullName = result.extractedData?.fullName,
                    idNumber = result.extractedData?.idNumber,
                    dob = result.extractedData?.dob,
                    confidenceScore = result.confidenceScore.toFloat(),
                    timestamp = System.currentTimeMillis(),
                    imagePath = savedPath,
                    rawJsonResponse = "",
                    serviceFee = 50.0,
                    paymentStatus = "PENDING",
                    isUtilityBill = result.documentType.equals("ELECTRICITY_BILL", ignoreCase = true) || 
                                     result.documentType.equals("UTILITY_BILL", ignoreCase = true),
                    billAmount = result.extractedData?.billAmount,
                    billDueDate = result.extractedData?.billDueDate,
                    consumerNumber = result.extractedData?.consumerNumber,
                    isBillPaid = false
                )

                val id = repository.insertDocument(entity)
                
                // Automatically fetch and select the new document
                val savedDoc = repository.getDocumentById(id.toInt())
                _selectedDocument.value = savedDoc
            } catch (e: Exception) {
                Log.e("DocumentViewModel", "Failed to process document", e)
                _errorMessage.value = "Failed to process document: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    /**
     * Complete payment for a document transaction
     */
    fun recordPayment(documentId: Int, paymentMethod: String, transactionId: String? = null) {
        viewModelScope.launch {
            val doc = repository.getDocumentById(documentId) ?: return@launch
            val updated = doc.copy(
                paymentStatus = "PAID",
                paymentMethod = paymentMethod,
                paymentTimestamp = System.currentTimeMillis(),
                transactionId = transactionId ?: "TXN-${UUID.randomUUID().toString().take(10).uppercase()}",
                isBillPaid = doc.isUtilityBill
            )
            repository.updateDocument(updated)
            
            // Refresh detail/selected view if it's currently selected
            if (_selectedDocument.value?.id == documentId) {
                _selectedDocument.value = updated
            }
        }
    }

    /**
     * Delete a single document record and clean its saved file
     */
    fun deleteDocument(id: Int) {
        viewModelScope.launch {
            val document = repository.getDocumentById(id) ?: return@launch
            repository.deleteDocumentById(id)
            if (document.imagePath != null) {
                try {
                    val file = File(document.imagePath)
                    if (file.exists()) {
                        file.delete()
                    }
                } catch (e: Exception) {
                    Log.e("DocumentViewModel", "Failed to delete file", e)
                }
            }
            if (_selectedDocument.value?.id == id) {
                _selectedDocument.value = null
            }
        }
    }

    /**
     * Clear all document history
     */
    fun clearAllDocuments() {
        viewModelScope.launch {
            try {
                val filesDir = getApplication<Application>().filesDir
                filesDir.listFiles()?.forEach { file ->
                    if (file.name.startsWith("doc_") && file.name.endsWith(".jpg")) {
                        file.delete()
                    }
                }
            } catch (e: Exception) {
                Log.e("DocumentViewModel", "Failed to clean up files", e)
            }
            repository.clearAll()
            _selectedDocument.value = null
        }
    }

    class Factory(
        private val application: Application,
        private val repository: DocumentRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DocumentViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return DocumentViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
