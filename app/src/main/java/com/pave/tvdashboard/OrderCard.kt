package com.pave.tvdashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

/**
 * TV-optimized Order Card component for displaying SCH_ORDERS documents
 * Enhanced with D-pad navigation and modal support
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderCard(
    order: OrderData,
    modifier: Modifier = Modifier,
    onOrderClick: (() -> Unit)? = null
) {
    val cardColor = getCardColor(order)
    val statusInfo = getStatusInfo(order)
    
    Card(
        onClick = onOrderClick ?: {},
        modifier = modifier
            .fillMaxWidth()
            .height(320.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp,
            pressedElevation = 12.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Header with order number and status
            OrderCardHeader(
                orderNumber = order.orderNumber,
                statusInfo = statusInfo
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Vehicle and Driver info
            VehicleDriverSection(
                vehicleNumber = order.vehicleNumber,
                driverName = order.driverName,
                driverPhone = order.driverPhone
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Client and Region info
            ClientRegionSection(
                clientName = order.clientName,
                clientPhone = order.clientPhone,
                regionName = order.regionName
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Product and Payment info
            ProductPaymentSection(
                productName = order.productName,
                productQuant = order.productQuant,
                productUnitPrice = order.productUnitPrice,
                total = order.total,
                toAccount = order.toAccount,
                paymentStatus = order.paymentStatus
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Dispatch and Delivery info
            DispatchDeliverySection(
                dispatchStatus = order.dispatchStatus,
                deliveryStatus = order.deliveryStatus,
                dispatchedTime = order.dispatchedTime,
                deliveredTime = order.deliveredTime,
                deliveryDate = order.deliveryDate
            )
        }
    }
}

@Composable
private fun OrderCardHeader(
    orderNumber: String,
    statusInfo: StatusInfo
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Order #$orderNumber",
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            ),
            color = Color.White
        )
        
        StatusChip(
            status = statusInfo.status,
            backgroundColor = statusInfo.color,
            icon = statusInfo.icon
        )
    }
}

@Composable
private fun VehicleDriverSection(
    vehicleNumber: String,
    driverName: String,
    driverPhone: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "🚛",
            fontSize = 20.sp
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = vehicleNumber.ifEmpty { "No Vehicle" },
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
            
            if (driverName.isNotEmpty()) {
                Text(
                    text = "$driverName • $driverPhone",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun ClientRegionSection(
    clientName: String,
    clientPhone: String,
    regionName: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = "Client",
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = clientName.ifEmpty { "No Client" },
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
            
            Row {
                if (clientPhone.isNotEmpty()) {
                    Text(
                        text = clientPhone,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                
                if (regionName.isNotEmpty()) {
                    if (clientPhone.isNotEmpty()) {
                        Text(
                            text = " • ",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Text(
                        text = regionName,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductPaymentSection(
    productName: String,
    productQuant: Int,
    productUnitPrice: Double,
    total: Double,
    toAccount: String,
    paymentStatus: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = productName.ifEmpty { "No Product" },
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
            
            Text(
                text = "Qty: $productQuant × ₹${String.format("%.2f", productUnitPrice)} = ₹${String.format("%.2f", total)}",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = Color.White.copy(alpha = 0.8f)
            )
        }
        
        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = if (toAccount == "CASH") "💰" else "🏦",
                fontSize = 20.sp
            )
            
            Text(
                text = if (toAccount == "CASH") "Cash" else "Account",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = Color.White,
                textAlign = TextAlign.End
            )
            
            if (!paymentStatus) {
                Text(
                    text = "Pending",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
private fun DispatchDeliverySection(
    dispatchStatus: Boolean,
    deliveryStatus: Boolean,
    dispatchedTime: Long,
    deliveredTime: Long,
    deliveryDate: Long
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Dispatch info
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (dispatchStatus) "✅" else "⏰",
                fontSize = 20.sp
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Column {
                Text(
                    text = if (dispatchStatus) "Dispatched" else "Not Dispatched",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White
                )
                
                if (dispatchStatus && dispatchedTime > 0) {
                    Text(
                        text = formatTime(dispatchedTime),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
        
        // Delivery info
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (deliveryStatus) "🎉" else "📦",
                fontSize = 20.sp
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = if (deliveryStatus) "Delivered" else "Pending",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White,
                    textAlign = TextAlign.End
                )
                
                if (deliveryStatus && deliveredTime > 0) {
                    Text(
                        text = formatTime(deliveredTime),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.End
                    )
                } else if (!deliveryStatus && isToday(deliveryDate)) {
                    Text(
                        text = "Scheduled Today",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChip(
    status: String,
    backgroundColor: Color,
    icon: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        modifier = Modifier.clip(RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                fontSize = 16.sp,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.width(4.dp))
            
            Text(
                text = status,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
        }
    }
}

/**
 * Determines the card color based on order status
 */
private fun getCardColor(order: OrderData): Color {
    return when {
        order.deliveryStatus -> Color(0xFF4CAF50) // GREEN - Completed
        order.dispatchStatus && !order.deliveryStatus -> Color(0xFF2196F3) // BLUE - Dispatched
        !order.dispatchStatus && isToday(order.deliveryDate) -> Color(0xFFFF9800) // YELLOW - Scheduled
        order.toAccount == "CASH" || !order.paymentStatus -> Color(0xFFF44336) // RED - Pay on delivery/Pending
        else -> Color(0xFF9E9E9E) // GRAY - Default
    }
}

/**
 * Gets status information for the order
 */
private fun getStatusInfo(order: OrderData): StatusInfo {
    return when {
        order.deliveryStatus -> StatusInfo(
            status = "Delivered",
            color = Color(0xFF2E7D32),
            icon = "🎉"
        )
        order.dispatchStatus && !order.deliveryStatus -> StatusInfo(
            status = "Dispatched",
            color = Color(0xFF1565C0),
            icon = "📦"
        )
        !order.dispatchStatus && isToday(order.deliveryDate) -> StatusInfo(
            status = "Scheduled",
            color = Color(0xFFE65100),
            icon = "⏰"
        )
        order.toAccount == "CASH" || !order.paymentStatus -> StatusInfo(
            status = "Pending Payment",
            color = Color(0xFFC62828),
            icon = "💰"
        )
        else -> StatusInfo(
            status = "Processing",
            color = Color(0xFF424242),
            icon = "⏳"
        )
    }
}

/**
 * Data class for status information
 */
private data class StatusInfo(
    val status: String,
    val color: Color,
    val icon: String
)

/**
 * Formats timestamp to readable time string
 */
private fun formatTime(timestamp: Long): String {
    if (timestamp <= 0) return ""
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

/**
 * Checks if the given timestamp is today
 */
private fun isToday(timestamp: Long): Boolean {
    val calendar = Calendar.getInstance()
    val today = Calendar.getInstance()
    calendar.timeInMillis = timestamp
    
    return calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
            calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
}

/**
 * Preview composable for OrderCard
 */
@Composable
fun OrderCardPreview() {
    val sampleOrder = OrderData(
        id = "order123",
        orderNumber = "ORD-2024-001",
        orgID = "org123",
        vehicleNumber = "KA-01-AB-1234",
        driverName = "John Doe",
        driverPhone = "+91 9876543210",
        clientName = "ABC Company",
        clientPhone = "+91 9876543211",
        regionName = "Bangalore Central",
        productName = "Construction Cement",
        productQuant = 100,
        productUnitPrice = 350.0,
        total = 35000.0,
        toAccount = "ACCOUNT",
        paymentStatus = true,
        dispatchStatus = true,
        deliveryStatus = false,
        dispatchedTime = System.currentTimeMillis() - 3600000, // 1 hour ago
        deliveredTime = 0L,
        deliveryDate = System.currentTimeMillis()
    )
    
    MaterialTheme {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            OrderCard(order = sampleOrder)
        }
    }
}
