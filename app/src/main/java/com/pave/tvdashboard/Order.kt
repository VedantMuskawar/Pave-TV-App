package com.pave.tvdashboard

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * Data class representing an Order from SCH_ORDERS collection
 * Matches the Firestore document structure exactly
 */
data class Order(
    @DocumentId val id: String = "",
    
    // Basic order information
    val orderNumber: String = "",
    val dmNumber: String = "", // DM Number field
    val orgID: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    
    // Vehicle and driver information
    val vehicleNumber: String = "",
    val driverName: String = "",
    val driverPhone: String = "",
    
    // Client and region information
    val clientName: String = "",
    val clientPhone: String = "",
    val address: String = "", // Address field
    val regionName: String = "",
    
    // Product information
    val productName: String = "",
    val productQuant: Int = 0,
    val productUnitPrice: Double = 0.0,
    val total: Double = 0.0, // productQuant * productUnitPrice
    
    // Payment information
    val toAccount: String = "", // "CASH" or account type
    val paySchedule: String = "",
    val paymentStatus: Boolean = false,
    
    // Dispatch and delivery information
    val dispatchStart: Long = 0L,
    val dispatchEnd: Long = 0L,
    val dispatchStatus: Boolean = false,
    val deliveryStatus: Boolean = false,
    val dispatchedTime: Long = 0L,
    val deliveredTime: Long = 0L,
    val deliveryDate: Long = System.currentTimeMillis(),
    
    // Order status and metadata
    val orderStatus: String = "", // e.g., "pending", "confirmed", "delivered"
    val totalQuantity: Int = 0,
    val totalValue: Double = 0.0,
    
    // Timestamps
    @ServerTimestamp val createdAt: Date? = null,
    @ServerTimestamp val updatedAt: Date? = null,
    val orderDate: Long = System.currentTimeMillis()
)
