package com.pave.tvdashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.text.SimpleDateFormat
import java.util.*

/**
 * Modal dialog for displaying full order details
 * TV-optimized with large fonts and D-pad navigation
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailModal(
    order: OrderData,
    isVisible: Boolean,
    onDismiss: () -> Unit
) {
    if (isVisible) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight(0.9f),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Order Details",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.buttonFocusable()
                        ) {
                            Text(
                                text = "Close",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Order Number and Status
                    OrderDetailSection(
                        title = "Order Information",
                        items = listOf(
                            "Order Number" to order.orderNumber,
                            "Status" to getOrderStatusDisplay(order),
                            "Order Date" to formatDateTime(order.orderDate)
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Vehicle and Driver Information
                    OrderDetailSection(
                        title = "Vehicle & Driver",
                        items = listOf(
                            "Vehicle Number" to order.vehicleNumber.ifEmpty { "Not assigned" },
                            "Driver Name" to order.driverName.ifEmpty { "Not assigned" },
                            "Driver Phone" to order.driverPhone.ifEmpty { "Not provided" }
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Client Information
                    OrderDetailSection(
                        title = "Client Information",
                        items = listOf(
                            "Client Name" to order.clientName.ifEmpty { "Not provided" },
                            "Client Phone" to order.clientPhone.ifEmpty { "Not provided" },
                            "Region" to order.regionName.ifEmpty { "Not specified" }
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Product Information
                    OrderDetailSection(
                        title = "Product Details",
                        items = listOf(
                            "Product Name" to order.productName.ifEmpty { "Not specified" },
                            "Quantity" to order.productQuant.toString(),
                            "Unit Price" to "₹${String.format("%.2f", order.productUnitPrice)}",
                            "Total Amount" to "₹${String.format("%.2f", order.total)}"
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Payment Information
                    OrderDetailSection(
                        title = "Payment Information",
                        items = listOf(
                            "Payment Type" to if (order.toAccount == "CASH") "Cash" else "Account",
                            "Payment Schedule" to order.paySchedule.ifEmpty { "Not specified" },
                            "Payment Status" to if (order.paymentStatus) "Paid" else "Pending"
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Dispatch and Delivery Information
                    OrderDetailSection(
                        title = "Dispatch & Delivery",
                        items = listOf(
                            "Dispatch Status" to if (order.dispatchStatus) "Dispatched" else "Not Dispatched",
                            "Delivery Status" to if (order.deliveryStatus) "Delivered" else "Pending",
                            "Dispatch Start" to formatDateTime(order.dispatchStart),
                            "Dispatch End" to formatDateTime(order.dispatchEnd),
                            "Dispatched Time" to formatDateTime(order.dispatchedTime),
                            "Delivered Time" to formatDateTime(order.deliveredTime),
                            "Delivery Date" to formatDateTime(order.deliveryDate)
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Summary Information
                    OrderDetailSection(
                        title = "Summary",
                        items = listOf(
                            "Total Quantity" to order.totalQuantity.toString(),
                            "Total Value" to "₹${String.format("%.2f", order.totalValue)}",
                            "Organization ID" to order.orgID
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderDetailSection(
    title: String,
    items: List<Pair<String, String>>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            items.forEach { (label, value) ->
                if (value.isNotEmpty() && value != "Not assigned" && value != "Not provided" && value != "Not specified") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$label:",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(0.4f)
                        )
                        
                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.6f)
                        )
                    }
                }
            }
        }
    }
}

private fun getOrderStatusDisplay(order: OrderData): String {
    return when {
        order.deliveryStatus -> "Delivered 🎉"
        order.dispatchStatus && !order.deliveryStatus -> "Dispatched 📦"
        !order.dispatchStatus && isToday(order.deliveryDate) -> "Scheduled Today ⏰"
        order.toAccount == "CASH" || !order.paymentStatus -> "Pending Payment 💰"
        else -> "Processing ⏳"
    }
}

private fun formatDateTime(timestamp: Long): String {
    if (timestamp <= 0) return "Not set"
    
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

private fun isToday(timestamp: Long): Boolean {
    val calendar = Calendar.getInstance()
    val today = Calendar.getInstance()
    calendar.timeInMillis = timestamp
    
    return calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
            calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
}
