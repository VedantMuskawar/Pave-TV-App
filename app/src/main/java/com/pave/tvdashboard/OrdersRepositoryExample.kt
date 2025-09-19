package com.pave.tvdashboard

import android.content.Context
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

/**
 * Example usage of OrdersRepository
 * This file demonstrates how to use the OrdersRepository in Compose UI
 */
@Composable
fun OrdersRepositoryUsageExample(
    context: Context,
    orgID: String
) {
    val ordersRepository = remember { OrdersRepository(context) }
    val coroutineScope = rememberCoroutineScope()
    
    // Collect today's orders from StateFlow
    val todayOrders by ordersRepository.todayOrders.collectAsStateWithLifecycle()
    val isLoading by ordersRepository.isLoading.collectAsStateWithLifecycle()
    val errorMessage by ordersRepository.errorMessage.collectAsStateWithLifecycle()
    
    // Start listening when the composable is first created
    LaunchedEffect(orgID) {
        ordersRepository.listenToTodayOrders(orgID)
    }
    
    // Clean up when leaving the screen
    DisposableEffect(Unit) {
        onDispose {
            ordersRepository.stopListening()
        }
    }
    
    // Example of one-shot fetch for calculations
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            val orders = ordersRepository.fetchOrdersToday(orgID)
            
            // Calculate aggregates
            val totalOrders = orders.size
            val totalQuantity = orders.sumOf { it.productQuant }
            val totalValue = orders.sumOf { it.total }
            val dispatchedCount = orders.count { it.dispatchStatus }
            val deliveredCount = orders.count { it.deliveryStatus }
            
            // Log or use the calculated values
            println("Today's Summary:")
            println("Total Orders: $totalOrders")
            println("Total Quantity: $totalQuantity")
            println("Total Value: ₹$totalValue")
            println("Dispatched: $dispatchedCount")
            println("Delivered: $deliveredCount")
        }
    }
    
    // UI can now use todayOrders, isLoading, and errorMessage
    // The orders will automatically update in real-time when Firestore changes
}

/**
 * Example of how to use OrdersRepository in a ViewModel
 */
class OrdersViewModel(context: Context) {
    private val ordersRepository = OrdersRepository(context)
    
    // Expose StateFlows to UI
    val todayOrders = ordersRepository.todayOrders
    val isLoading = ordersRepository.isLoading
    val errorMessage = ordersRepository.errorMessage
    
    fun startListeningToOrders(orgID: String) {
        ordersRepository.listenToTodayOrders(orgID)
    }
    
    suspend fun getOrdersForCalculation(orgID: String): List<Order> {
        return ordersRepository.fetchOrdersToday(orgID)
    }
    
    fun stopListening() {
        ordersRepository.stopListening()
    }
    
    fun isCurrentlyListening(): Boolean {
        return ordersRepository.isListening()
    }
    
    fun getCurrentOrders(): List<Order> {
        return ordersRepository.getCurrentTodayOrders()
    }
    
    fun clear() {
        ordersRepository.clear()
    }
}
