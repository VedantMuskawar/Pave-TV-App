package com.pave.tvdashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.pave.tvdashboard.Order
import java.text.SimpleDateFormat
import java.util.*

/**
 * Enhanced Order Card with professional TV-optimized design
 */
// Optimized dynamic text sizing function with caching
private val textSizeCache = mutableMapOf<Pair<String, Float>, Float>()

@Composable
private fun calculateTextSize(text: String, baseSize: Float): Float {
    val key = text to baseSize
    return textSizeCache.getOrPut(key) {
        when {
            text.length <= 8 -> baseSize
            text.length <= 12 -> baseSize * 0.9f
            text.length <= 16 -> baseSize * 0.8f
            else -> baseSize * 0.7f
        }
    }
}

@Composable
fun NewOrderCard(
    order: Order,
    modifier: Modifier = Modifier,
    onOrderClick: (Order) -> Unit = {}
) {
    val focusRequester = remember(order.id) { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }
    
    // Memoize expensive calculations
    val colorData = remember(order.deliveryStatus, order.dispatchStatus) {
        when {
            order.deliveryStatus && order.dispatchStatus -> listOf(
                Color(0xFF0A84FF), // Apple Blue - Delivered
                Color(0xFF0A84FF).copy(alpha = 0.2f), // Blue overlay
                Color(0xFF0A84FF).copy(alpha = 0.35f), // Blue border
                Icons.Filled.CheckCircle
            )
            order.deliveryStatus && !order.dispatchStatus -> listOf(
                Color(0xFFFFD60A), // Apple Yellow - Dispatched
                Color(0xFFFFD60A).copy(alpha = 0.2f), // Yellow overlay
                Color(0xFFFFD60A).copy(alpha = 0.45f), // Yellow border
                Icons.Filled.Info
            )
            !order.deliveryStatus && !order.dispatchStatus -> listOf(
                Color(0xFFFF453A), // Apple Red - Pending
                Color(0xFFFF453A).copy(alpha = 0.2f), // Red overlay
                Color(0xFFFF453A).copy(alpha = 0.4f), // Red border
                Icons.Filled.Warning
            )
            else -> listOf(
                Color(0xFF8E8E93), // Apple Gray - Default
                Color(0xFF8E8E93).copy(alpha = 0.2f), // Gray overlay
                Color(0xFF8E8E93).copy(alpha = 0.35f), // Gray border
                Icons.Filled.Info
            )
        }
    }
    
    val paymentTextColor = remember(order.paySchedule) {
        when (order.paySchedule) {
            "POD", "CASH" -> Color(0xFF4CAF50) // Green for Cash
            "PL", "CREDIT" -> Color(0xFF2196F3) // Blue for Credit
            else -> Color(0xFFFFC107) // Orange for Pay on Delivery
        }
    }
    
    val totalValue = remember(order.productQuant, order.productUnitPrice) {
        order.productQuant * order.productUnitPrice
    }
    
    val dispatchTimeRange = remember(order.dispatchStart, order.dispatchEnd) {
        formatDispatchTimeRange(order.dispatchStart, order.dispatchEnd)
    }
    
    val paymentDisplay = remember(order.paySchedule) {
        when (order.paySchedule) {
            "POD" -> "Cash"
            "PL" -> "Credit"
            else -> order.paySchedule
        }
    }
    
    val baseColor = colorData[0] as Color
    val glossyColor = colorData[1] as Color
    val paymentColor = colorData[2] as Color
    val statusIcon = colorData[3] as ImageVector
    
    Card(
        modifier = modifier
            .width(200.dp)
            .height(140.dp)
            .shadow(
                elevation = if (isFocused) 20.dp else 8.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color.Black.copy(alpha = 0.3f),
                spotColor = Color.Black.copy(alpha = 0.4f)
            )
            .focusRequester(focusRequester)
            .focusable()
            .scale(if (isFocused) 1.05f else 1.0f)
            .border(
                width = if (isFocused) 3.dp else 0.dp,
                color = Color(0xFF0A84FF),
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = Color(0xFF1C1C1E).copy(alpha = 0.75f), // Semi-transparent dark base
                    shape = RoundedCornerShape(20.dp)
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.08f), // Subtle white border
                    shape = RoundedCornerShape(20.dp)
                )
        ) {
            // Status-based color overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        color = glossyColor, // Status color overlay
                        shape = RoundedCornerShape(20.dp)
                    )
            )
            
            // Glassmorphism highlight effect
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.15f), // Stronger highlight
                                Color.Transparent
                            ),
                            center = androidx.compose.ui.geometry.Offset(0.3f, 0.3f),
                            radius = 200f
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
            )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Section: Vehicle and Time Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Vehicle Info
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Home,
                        contentDescription = "Vehicle",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Vehicle: ${order.vehicleNumber.ifEmpty { "N/A" }}",
                        fontSize = calculateTextSize(order.vehicleNumber.ifEmpty { "N/A" }, 13f).sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Dispatch Time
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "Time",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = dispatchTimeRange,
                        fontSize = calculateTextSize(dispatchTimeRange, 13f).sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            
            // Client Name Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Client",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = order.clientName.ifEmpty { "N/A" },
                        fontSize = calculateTextSize(order.clientName.ifEmpty { "N/A" }, 13f).sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            
            // Main Details Section - Simplified
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Location
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "Location",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Region: ${order.address.ifEmpty { "N/A" }}, ${order.regionName.ifEmpty { "N/A" }}",
                        fontSize = calculateTextSize("${order.address.ifEmpty { "N/A" }}, ${order.regionName.ifEmpty { "N/A" }}", 12f).sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Product Info
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = "Product",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Product: ${order.productName.ifEmpty { "N/A" }}",
                        fontSize = calculateTextSize(order.productName.ifEmpty { "N/A" }, 12f).sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Payment and Total in a row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = "Payment",
                            tint = paymentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Payment: $paymentDisplay",
                            fontSize = calculateTextSize(paymentDisplay, 12f).sp,
                            fontWeight = FontWeight.Medium,
                            color = paymentTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Total",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Total: ₹${totalValue.toInt()}",
                            fontSize = calculateTextSize(totalValue.toString(), 12f).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                
                // DM Number
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "DM Number",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "DM: #${order.dmNumber.ifEmpty { "N/A" }}",
                        fontSize = calculateTextSize(order.dmNumber.ifEmpty { "N/A" }, 12f).sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        }
    }
    
    // Handle focus changes
    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }
}

/**
 * Format dispatch time range
 */
private fun formatDispatchTimeRange(dispatchStart: Long?, dispatchEnd: Long?): String {
    if (dispatchStart == null || dispatchEnd == null) return "N/A"
    
    val startTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(dispatchStart))
    val endTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(dispatchEnd))
    
    return "$startTime - $endTime"
}
