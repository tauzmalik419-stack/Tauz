package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "processed_documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val documentType: String,
    val isValid: Boolean,
    val reasonIfInvalid: String?,
    val fullName: String?,
    val idNumber: String?,
    val dob: String?,
    val confidenceScore: Float,
    val timestamp: Long,
    val imagePath: String?, // Saved internal file path
    val rawJsonResponse: String,
    val serviceFee: Double = 50.0,
    val paymentStatus: String = "PENDING", // PENDING, PAID
    val paymentMethod: String? = null, // CASH, UPI, CARD
    val paymentTimestamp: Long? = null,
    val transactionId: String? = null,
    val isUtilityBill: Boolean = false,
    val billAmount: Double? = null,
    val billDueDate: String? = null,
    val consumerNumber: String? = null,
    val isBillPaid: Boolean = false
)
