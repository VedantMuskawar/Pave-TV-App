package com.pave.tvdashboard

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.util.*

/**
 * Repository for managing summary data and orders from Firestore
 */
class SummaryRepository(private val context: Context) {

    private val firestore = FirebaseFirestore.getInstance()
    private val prefs: SharedPreferences = context.getSharedPreferences("app_session", Context.MODE_PRIVATE)

    // State flows for UI updates
    private val _summaryData = MutableStateFlow(SummaryData())
    val summaryData: StateFlow<SummaryData> = _summaryData.asStateFlow()

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _isLoadingSummary = MutableStateFlow(false)
    val isLoadingSummary: StateFlow<Boolean> = _isLoadingSummary.asStateFlow()

    private val _isLoadingOrders = MutableStateFlow(false)
    val isLoadingOrders: StateFlow<Boolean> = _isLoadingOrders.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    companion object {
        private const val TAG = "SummaryRepository"
        private const val COLLECTION_ORDERS = "SCH_ORDERS"
    }

    /**
     * Get today's start and end timestamps
     */
    private fun getTodayTimestamps(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        
        // Start of day (00:00:00)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis
        
        // End of day (23:59:59.999)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfDay = calendar.timeInMillis
        
        // Debug logging
        Log.d(TAG, "Today's date range:")
        Log.d(TAG, "Start: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(java.util.Date(startOfDay))}")
        Log.d(TAG, "End: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(java.util.Date(endOfDay))}")
        Log.d(TAG, "Current time: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(java.util.Date(System.currentTimeMillis()))}")
        
        return Pair(startOfDay, endOfDay)
    }

    /**
     * Get current organization ID from SharedPreferences
     */
    private fun getCurrentOrgId(): String? {
        return prefs.getString("currentOrgId", null)
    }

    /**
     * Fetch today's summary data for the selected organization
     */
    suspend fun fetchTodaysSummary(): SummaryData {
        val orgId = getCurrentOrgId()
        if (orgId == null) {
            Log.e(TAG, "No organization selected")
            throw Exception("No organization selected. Please select an organization first.")
        }

        return try {
            _isLoadingSummary.value = true
            _errorMessage.value = null
            
            val (startOfDay, endOfDay) = getTodayTimestamps()
            Log.d(TAG, "Fetching summary for org: $orgId, from: $startOfDay to: $endOfDay")

            // Optimized query using composite index: orgID + deliveryDate
            // Convert Long timestamps to Firestore Timestamps for proper querying
            val startTimestamp = com.google.firebase.Timestamp(startOfDay / 1000, (startOfDay % 1000).toInt() * 1000000)
            val endTimestamp = com.google.firebase.Timestamp(endOfDay / 1000, (endOfDay % 1000).toInt() * 1000000)
            
            Log.d(TAG, "Query timestamps - Start: $startTimestamp, End: $endTimestamp")
            
            
            val querySnapshot = firestore
                .collection(COLLECTION_ORDERS)
                .whereEqualTo("orgID", orgId)
                .whereGreaterThanOrEqualTo("deliveryDate", startTimestamp)
                .whereLessThanOrEqualTo("deliveryDate", endTimestamp)
                .orderBy("deliveryDate", Query.Direction.DESCENDING)
                .limit(20) // Limit to 20 orders for performance
                .get()
                .await()

            val allOrders = querySnapshot.documents.mapNotNull { document ->
                try {
                    val data = document.data
                    if (data != null) {
                        Order(
                            id = document.id,
                            orderNumber = data["orderNumber"] as? String ?: "",
                            dmNumber = data["dmNumber"] as? String ?: "",
                            orgID = data["orgID"] as? String ?: "",
                            customerName = data["customerName"] as? String ?: "",
                            customerPhone = data["customerPhone"] as? String ?: "",
                            totalQuantity = (data["totalQuantity"] as? Number)?.toInt() ?: 0,
                            totalValue = (data["totalValue"] as? Number)?.toDouble() ?: 0.0,
                            orderStatus = data["orderStatus"] as? String ?: "",
                            orderDate = (data["orderDate"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                            createdAt = null, // Will be set by @ServerTimestamp
                            updatedAt = null, // Will be set by @ServerTimestamp
                            
                            // Additional fields for detailed order card
                            vehicleNumber = data["vehicleNumber"] as? String ?: "",
                            driverName = data["driverName"] as? String ?: "",
                            driverPhone = data["driverPhone"] as? String ?: "",
                            clientName = data["clientName"] as? String ?: "",
                            clientPhone = data["clientPhone"] as? String ?: "",
                            address = data["address"] as? String ?: "",
                            regionName = data["regionName"] as? String ?: "",
                            productName = data["productName"] as? String ?: "",
                            productQuant = (data["productQuant"] as? Number)?.toInt() ?: 0,
                            productUnitPrice = (data["productUnitPrice"] as? Number)?.toDouble() ?: 0.0,
                            total = (data["total"] as? Number)?.toDouble() ?: 0.0,
                            toAccount = data["toAccount"] as? String ?: "",
                            paySchedule = data["paySchedule"] as? String ?: "",
                            paymentStatus = data["paymentStatus"] as? Boolean ?: false,
                            dispatchStart = try {
                                when (val dispatchStartValue = data["dispatchStart"]) {
                                    is com.google.firebase.Timestamp -> dispatchStartValue.toDate().time
                                    is Number -> dispatchStartValue.toLong()
                                    else -> 0L
                                }
                            } catch (e: Exception) { 0L },
                            dispatchEnd = try {
                                when (val dispatchEndValue = data["dispatchEnd"]) {
                                    is com.google.firebase.Timestamp -> dispatchEndValue.toDate().time
                                    is Number -> dispatchEndValue.toLong()
                                    else -> 0L
                                }
                            } catch (e: Exception) { 0L },
                            dispatchStatus = data["dispatchStatus"] as? Boolean ?: false,
                            deliveryStatus = data["deliveryStatus"] as? Boolean ?: false,
                            dispatchedTime = try {
                                when (val dispatchedTimeValue = data["dispatchedTime"]) {
                                    is com.google.firebase.Timestamp -> dispatchedTimeValue.toDate().time
                                    is Number -> dispatchedTimeValue.toLong()
                                    else -> 0L
                                }
                            } catch (e: Exception) { 0L },
                            deliveredTime = try {
                                when (val deliveredTimeValue = data["deliveredTime"]) {
                                    is com.google.firebase.Timestamp -> deliveredTimeValue.toDate().time
                                    is Number -> deliveredTimeValue.toLong()
                                    else -> 0L
                                }
                            } catch (e: Exception) { 0L },
                            deliveryDate = try {
                                when (val deliveryDateValue = data["deliveryDate"]) {
                                    is com.google.firebase.Timestamp -> deliveryDateValue.toDate().time
                                    is Number -> deliveryDateValue.toLong()
                                    else -> System.currentTimeMillis()
                                }
                            } catch (e: Exception) {
                                Log.w(TAG, "Error parsing deliveryDate: ${e.message}")
                                System.currentTimeMillis()
                            }
                        )
                    } else {
                        Log.w(TAG, "Document ${document.id} has null data")
                        null
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing order document ${document.id}: ${e.message}")
                    null
                }
            }

            // Server-side filtering is now handled by Firestore query
            // No need for client-side filtering since we're using composite index
            val orders = allOrders
            
            Log.d(TAG, "Orders fetched from server: ${orders.size}")
            Log.d(TAG, "Using composite index: orgID + deliveryDate")

            // Calculate aggregates
            val totalOrdersToday = orders.size
            val totalQuantityToday = orders.sumOf { it.totalQuantity }
            val totalValueToday = orders.sumOf { it.totalValue }

            val summary = SummaryData(
                totalOrdersToday = totalOrdersToday,
                totalQuantityToday = totalQuantityToday,
                totalValueToday = totalValueToday,
                lastUpdated = System.currentTimeMillis()
            )

            Log.d(TAG, "Summary calculated - Orders: $totalOrdersToday, Quantity: $totalQuantityToday, Value: $totalValueToday")
            _summaryData.value = summary
            _orders.value = orders // Store orders for UI display
            _isLoadingSummary.value = false
            
            summary
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching summary: ${e.message}", e)
            _errorMessage.value = when (e) {
                is com.google.firebase.firestore.FirebaseFirestoreException -> {
                    when (e.code) {
                        com.google.firebase.firestore.FirebaseFirestoreException.Code.UNAVAILABLE -> "Network unavailable. Please check your connection."
                        com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED -> "Permission denied. Please contact administrator."
                        com.google.firebase.firestore.FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> "Request timeout. Please try again."
                        else -> "Database error: ${e.message}"
                    }
                }
                else -> "Error loading summary: ${e.message}"
            }
            _isLoadingSummary.value = false
            SummaryData()
        }
    }

    /**
     * Fetch recent orders for the selected organization
     */
    suspend fun fetchRecentOrders(limit: Int = 50): List<Order> {
        val orgId = getCurrentOrgId()
        if (orgId == null) {
            Log.e(TAG, "No organization selected")
            throw Exception("No organization selected. Please select an organization first.")
        }

        return try {
            _isLoadingOrders.value = true
            _errorMessage.value = null
            Log.d(TAG, "Fetching recent orders for org: $orgId")

            val (startOfDay, endOfDay) = getTodayTimestamps()

            // Optimized query using composite index: orgID + deliveryDate
            // Convert Long timestamps to Firestore Timestamps for proper querying
            val startTimestamp = com.google.firebase.Timestamp(startOfDay / 1000, (startOfDay % 1000).toInt() * 1000000)
            val endTimestamp = com.google.firebase.Timestamp(endOfDay / 1000, (endOfDay % 1000).toInt() * 1000000)
            
            Log.d(TAG, "Query timestamps - Start: $startTimestamp, End: $endTimestamp")

            val querySnapshot = firestore
                .collection(COLLECTION_ORDERS)
                .whereEqualTo("orgID", orgId)
                .whereGreaterThanOrEqualTo("deliveryDate", startTimestamp)
                .whereLessThanOrEqualTo("deliveryDate", endTimestamp)
                .orderBy("deliveryDate", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()

            val orders = querySnapshot.documents.mapNotNull { document ->
                try {
                    val data = document.data
                    if (data != null) {
                        Order(
                            id = document.id,
                            orderNumber = data["orderNumber"] as? String ?: "",
                            dmNumber = data["dmNumber"] as? String ?: "",
                            orgID = data["orgID"] as? String ?: "",
                            customerName = data["customerName"] as? String ?: "",
                            customerPhone = data["customerPhone"] as? String ?: "",
                            totalQuantity = (data["totalQuantity"] as? Number)?.toInt() ?: 0,
                            totalValue = (data["totalValue"] as? Number)?.toDouble() ?: 0.0,
                            orderStatus = data["orderStatus"] as? String ?: "",
                            orderDate = (data["orderDate"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                            createdAt = null, // Will be set by @ServerTimestamp
                            updatedAt = null, // Will be set by @ServerTimestamp
                            
                            // Additional fields for detailed order card
                            vehicleNumber = data["vehicleNumber"] as? String ?: "",
                            driverName = data["driverName"] as? String ?: "",
                            driverPhone = data["driverPhone"] as? String ?: "",
                            clientName = data["clientName"] as? String ?: "",
                            clientPhone = data["clientPhone"] as? String ?: "",
                            address = data["address"] as? String ?: "",
                            regionName = data["regionName"] as? String ?: "",
                            productName = data["productName"] as? String ?: "",
                            productQuant = (data["productQuant"] as? Number)?.toInt() ?: 0,
                            productUnitPrice = (data["productUnitPrice"] as? Number)?.toDouble() ?: 0.0,
                            total = (data["total"] as? Number)?.toDouble() ?: 0.0,
                            toAccount = data["toAccount"] as? String ?: "",
                            paySchedule = data["paySchedule"] as? String ?: "",
                            paymentStatus = data["paymentStatus"] as? Boolean ?: false,
                            dispatchStart = try {
                                when (val dispatchStartValue = data["dispatchStart"]) {
                                    is com.google.firebase.Timestamp -> dispatchStartValue.toDate().time
                                    is Number -> dispatchStartValue.toLong()
                                    else -> 0L
                                }
                            } catch (e: Exception) { 0L },
                            dispatchEnd = try {
                                when (val dispatchEndValue = data["dispatchEnd"]) {
                                    is com.google.firebase.Timestamp -> dispatchEndValue.toDate().time
                                    is Number -> dispatchEndValue.toLong()
                                    else -> 0L
                                }
                            } catch (e: Exception) { 0L },
                            dispatchStatus = data["dispatchStatus"] as? Boolean ?: false,
                            deliveryStatus = data["deliveryStatus"] as? Boolean ?: false,
                            dispatchedTime = try {
                                when (val dispatchedTimeValue = data["dispatchedTime"]) {
                                    is com.google.firebase.Timestamp -> dispatchedTimeValue.toDate().time
                                    is Number -> dispatchedTimeValue.toLong()
                                    else -> 0L
                                }
                            } catch (e: Exception) { 0L },
                            deliveredTime = try {
                                when (val deliveredTimeValue = data["deliveredTime"]) {
                                    is com.google.firebase.Timestamp -> deliveredTimeValue.toDate().time
                                    is Number -> deliveredTimeValue.toLong()
                                    else -> 0L
                                }
                            } catch (e: Exception) { 0L },
                            deliveryDate = try {
                                when (val deliveryDateValue = data["deliveryDate"]) {
                                    is com.google.firebase.Timestamp -> deliveryDateValue.toDate().time
                                    is Number -> deliveryDateValue.toLong()
                                    else -> System.currentTimeMillis()
                                }
                            } catch (e: Exception) {
                                Log.w(TAG, "Error parsing deliveryDate: ${e.message}")
                                System.currentTimeMillis()
                            }
                        )
                    } else {
                        Log.w(TAG, "Document ${document.id} has null data")
                        null
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing order document ${document.id}: ${e.message}")
                    null
                }
            }

            // Server-side filtering and sorting is now handled by Firestore query
            // No need for client-side processing since we're using composite index
            val recentOrders = orders

            Log.d(TAG, "Successfully fetched ${recentOrders.size} orders using composite index")
            _orders.value = recentOrders
            _isLoadingOrders.value = false
            
            recentOrders
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching orders: ${e.message}")
            _errorMessage.value = "Error loading orders: ${e.message}"
            _isLoadingOrders.value = false
            emptyList()
        }
    }

    /**
     * Get order status display name with color
     */
    fun getOrderStatusDisplay(status: String): String {
        return when (status.lowercase()) {
            "pending" -> "Pending"
            "confirmed" -> "Confirmed"
            "processing" -> "Processing"
            "shipped" -> "Shipped"
            "delivered" -> "Delivered"
            "cancelled" -> "Cancelled"
            else -> status.replaceFirstChar { it.uppercase() }
        }
    }

    /**
     * Format currency value
     */
    fun formatCurrency(amount: Double): String {
        return String.format("₹%.2f", amount)
    }

    /**
     * Format date for display
     */
    fun formatDate(timestamp: Long): String {
        val date = Date(timestamp)
        val calendar = Calendar.getInstance()
        calendar.time = date
        return String.format(
            "%02d/%02d/%04d",
            calendar.get(Calendar.DAY_OF_MONTH),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.YEAR)
        )
    }

    /**
     * Refresh both summary and orders data
     */
    suspend fun refreshAllData() {
        val orgId = getCurrentOrgId()
        if (orgId != null) {
            fetchTodaysSummary()
            fetchRecentOrders()
        }
    }
}