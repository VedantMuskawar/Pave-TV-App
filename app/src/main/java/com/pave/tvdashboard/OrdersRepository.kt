package com.pave.tvdashboard

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await
import java.util.*

/**
 * Repository for managing Order data from SCH_ORDERS collection
 * Provides real-time listening and one-shot fetching capabilities
 */
class OrdersRepository(private val context: Context) {

    private val firestore = FirebaseFirestore.getInstance()
    
    // Active listener registration for cleanup
    private var activeListener: ListenerRegistration? = null
    
    // StateFlow for today's orders
    private val _todayOrders = MutableStateFlow<List<Order>>(emptyList())
    val todayOrders: StateFlow<List<Order>> = _todayOrders
    
    // StateFlow for loading state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    // StateFlow for error messages
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    /**
     * Starts listening to today's orders for the specified organization
     * Automatically updates the StateFlow when orders change
     */
    fun listenToTodayOrders(orgID: String) {
        // Clean up any existing listener
        stopListening()
        
        _isLoading.value = true
        _errorMessage.value = null
        
        try {
            val (startOfDay, endOfDay) = getTodayTimeRange()
            
            Log.d("OrdersRepository", "Listening to today's orders for org: $orgID from $startOfDay to $endOfDay")
            
            // Simplified query - no composite index required
            val query = firestore.collection("SCH_ORDERS")
                .whereEqualTo("orgID", orgID)
            
            activeListener = query.addSnapshotListener { snapshot, error ->
                _isLoading.value = false
                
                if (error != null) {
                    Log.e("OrdersRepository", "Error listening to orders", error)
                    _errorMessage.value = "Error loading orders: ${error.message}"
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val allOrders = snapshot.documents.mapNotNull { document ->
                        try {
                            val order = document.toObject(Order::class.java)
                            order?.copy(id = document.id)
                        } catch (e: Exception) {
                            Log.e("OrdersRepository", "Error parsing order document ${document.id}: ${e.message}", e)
                            null
                        }
                    }
                    
                    // Client-side filtering for today's orders (no index required)
                    val (startOfDay, endOfDay) = getTodayTimeRange()
                    val todayOrders = allOrders.filter { order ->
                        order.deliveryDate >= startOfDay && order.deliveryDate <= endOfDay
                    }.sortedBy { it.dispatchStart }
                    
                    _todayOrders.value = todayOrders
                    _errorMessage.value = null
                    Log.d("OrdersRepository", "Updated orders: ${todayOrders.size} orders received")
                } else {
                    Log.w("OrdersRepository", "Snapshot is null")
                    _errorMessage.value = "No data received from server"
                }
            }
            
        } catch (e: Exception) {
            Log.e("OrdersRepository", "Error setting up listener", e)
            _errorMessage.value = "Error setting up order listener: ${e.message}"
            _isLoading.value = false
        }
    }
    
    /**
     * One-shot fetch of today's orders for aggregates and calculations
     */
    suspend fun fetchOrdersToday(orgID: String): List<Order> {
        _isLoading.value = true
        _errorMessage.value = null
        
        try {
            val (startOfDay, endOfDay) = getTodayTimeRange()
            
            Log.d("OrdersRepository", "Fetching today's orders for org: $orgID from $startOfDay to $endOfDay")
            
            // Simplified query - no composite index required
            val snapshot = firestore.collection("SCH_ORDERS")
                .whereEqualTo("orgID", orgID)
                .get()
                .await()
            
            val allOrders = snapshot.documents.mapNotNull { document ->
                try {
                    val order = document.toObject(Order::class.java)
                    order?.copy(id = document.id)
                } catch (e: Exception) {
                    Log.e("OrdersRepository", "Error parsing order document ${document.id}: ${e.message}", e)
                    null
                }
            }
            
            // Client-side filtering for today's orders (no index required)
            val orders = allOrders.filter { order ->
                order.deliveryDate >= startOfDay && order.deliveryDate <= endOfDay
            }.sortedBy { it.dispatchStart }
            
            Log.d("OrdersRepository", "Fetched ${orders.size} orders for today")
            _errorMessage.value = null
            return orders
            
        } catch (e: Exception) {
            Log.e("OrdersRepository", "Error fetching today's orders", e)
            _errorMessage.value = "Error fetching orders: ${e.message}"
            return emptyList()
        } finally {
            _isLoading.value = false
        }
    }
    
    /**
     * Stops the active listener to prevent memory leaks
     */
    fun stopListening() {
        activeListener?.remove()
        activeListener = null
        Log.d("OrdersRepository", "Stopped listening to orders")
    }
    
    /**
     * Computes start and end of today in the device's default timezone
     */
    private fun getTodayTimeRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        
        // Start of day (00:00:00.000)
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
        
        return Pair(startOfDay, endOfDay)
    }
    
    /**
     * Gets current today's orders from StateFlow (non-suspending)
     */
    fun getCurrentTodayOrders(): List<Order> {
        return _todayOrders.value
    }
    
    /**
     * Clears the current orders and stops listening
     */
    fun clear() {
        stopListening()
        _todayOrders.value = emptyList()
        _errorMessage.value = null
        _isLoading.value = false
        Log.d("OrdersRepository", "Cleared orders repository")
    }
    
    /**
     * Checks if currently listening to orders
     */
    fun isListening(): Boolean {
        return activeListener != null
    }
}
