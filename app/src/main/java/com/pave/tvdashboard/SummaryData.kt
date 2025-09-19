package com.pave.tvdashboard

/**
 * Data class representing today's summary statistics
 */
data class SummaryData(
    val totalOrdersToday: Int = 0,
    val totalQuantityToday: Int = 0,
    val totalValueToday: Double = 0.0,
    val lastUpdated: Long = System.currentTimeMillis()
)

/**
 * Data class representing an order from SCH_ORDERS collection
 */
data class OrderData(
    val id: String = "", // Document ID
    val orderNumber: String = "",
    val orgID: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val totalQuantity: Int = 0,
    val totalValue: Double = 0.0,
    val orderStatus: String = "", // e.g., "pending", "confirmed", "delivered"
    val orderDate: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val items: List<OrderItem> = emptyList(),
    
    // Additional fields for detailed order card
    val vehicleNumber: String = "",
    val driverName: String = "",
    val driverPhone: String = "",
    val clientName: String = "",
    val clientPhone: String = "",
    val regionName: String = "",
    val productName: String = "",
    val productQuant: Int = 0,
    val productUnitPrice: Double = 0.0,
    val total: Double = 0.0, // productQuant * productUnitPrice
    val toAccount: String = "", // "CASH" or account type
    val paySchedule: String = "",
    val paymentStatus: Boolean = false,
    val dispatchStart: Long = 0L,
    val dispatchEnd: Long = 0L,
    val dispatchStatus: Boolean = false,
    val deliveryStatus: Boolean = false,
    val dispatchedTime: Long = 0L,
    val deliveredTime: Long = 0L,
    val deliveryDate: Long = System.currentTimeMillis()
)

/**
 * Data class representing an order item
 */
data class OrderItem(
    val productName: String = "",
    val quantity: Int = 0,
    val unitPrice: Double = 0.0,
    val totalPrice: Double = 0.0
)
