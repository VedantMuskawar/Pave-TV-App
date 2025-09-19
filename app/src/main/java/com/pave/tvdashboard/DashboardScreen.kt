package com.pave.tvdashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

/**
 * TV-optimized Dashboard Screen with Modern Dark Theme
 * Matches the UI design from the reference image
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    authManager: AuthManager,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val membershipRepository = remember { MembershipRepository(context) }
    val summaryRepository = remember { SummaryRepository(context) }
    val coroutineScope = rememberCoroutineScope()

    // Collect state from repositories
    val orders by summaryRepository.orders.collectAsStateWithLifecycle()
    val isLoadingOrders by summaryRepository.isLoadingOrders.collectAsStateWithLifecycle()
    val errorMessage by summaryRepository.errorMessage.collectAsStateWithLifecycle()

    // Get current organization
    val (currentOrgId, currentOrgName) = membershipRepository.getCurrentOrganization()

    // Focus management
    val firstOrderFocusRequester = rememberFocusRequester()

    // Load data when organization changes
    LaunchedEffect(currentOrgId) {
        if (currentOrgId != null) {
            coroutineScope.launch {
                summaryRepository.fetchRecentOrders()
            }
        }
    }

    // Request initial focus on first order card
    requestInitialFocus(firstOrderFocusRequester, orders.isNotEmpty())

    // Dark theme colors
    val darkBackground = Color(0xFF1A1A1A)
    val cardBackground = Color(0xFF2D2D2D)
    val primaryBlue = Color(0xFF007AFF)
    val accentGray = Color(0xFF3A3A3A)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(darkBackground)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Navigation Header
            TopNavigationHeader(
                currentOrgName = currentOrgName,
                onSignOut = {
                    authManager.signOut()
                    membershipRepository.clearSelectedOrganization()
                    onNavigateToLogin()
                }
            )

            // Main Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp)
            ) {
                // Page Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📅",
                        fontSize = 48.sp,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                    Text(
                        text = "Scheduled Orders",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Vehicle Filters
                VehicleFilters()

                Spacer(modifier = Modifier.height(32.dp))

                // Orders Grid
                if (isLoadingOrders) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(64.dp),
                            color = primaryBlue
                        )
                    }
                } else if (errorMessage != null) {
                    ErrorCard(errorMessage = errorMessage!!) {
                        coroutineScope.launch { summaryRepository.fetchRecentOrders() }
                    }
                } else if (orders.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No orders found.",
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 32.sp),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    val gridState = rememberLazyGridState()
                    val focusRequesters = rememberFocusRequesters(orders.size)

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3), // 3 columns like in the image
                        state = gridState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(orders) { order ->
                            ModernOrderCard(
                                order = order,
                                modifier = Modifier.gridItemFocusable(
                                    index = orders.indexOf(order),
                                    focusRequesters = focusRequesters,
                                    isFirstRow = orders.indexOf(order) < 3
                                ),
                                onOrderClick = {
                                    // Handle order click - could open modal or navigate
                                    println("Order clicked: ${order.orderNumber}")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopNavigationHeader(
    currentOrgName: String?,
    onSignOut: () -> Unit
) {
    val primaryBlue = Color(0xFF007AFF)
    val darkBackground = Color(0xFF1A1A1A)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(darkBackground)
            .padding(32.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Page title
        Text(
            text = "Scheduled Orders",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold
            ),
            color = Color.White
        )

        // Center: Navigation menu
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "Home",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                color = Color.White
            )
            Text(
                text = "Scheduled Orders",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                color = Color.White,
                modifier = Modifier
                    .background(primaryBlue)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Text(
                text = "Dashboard",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                color = Color.White
            )
        }

        // Right: User profile section
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = currentOrgName ?: "LIT",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
            
            // Profile circle
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(primaryBlue, CircleShape)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "VM",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
            }
            
            Column {
                Text(
                    text = "Vedant Muskawar",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White
                )
                Text(
                    text = "+919022933919",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VehicleFilters() {
    val primaryBlue = Color(0xFF007AFF)
    val accentGray = Color(0xFF3A3A3A)
    
    var selectedVehicle by remember { mutableStateOf("All Vehicles") }
    
    val vehicles = listOf(
        "All Vehicles", "MH34 AB8930", "MH34 AV2039", "MH34 BC4567", "MH34 CD7890"
    )
    
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        vehicles.forEach { vehicle ->
            FilterButton(
                text = "🚛 $vehicle",
                isSelected = selectedVehicle == vehicle,
                onClick = { selectedVehicle = vehicle },
                backgroundColor = if (selectedVehicle == vehicle) primaryBlue else accentGray
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    backgroundColor: Color
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = backgroundColor),
        modifier = Modifier.height(48.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModernOrderCard(
    order: Order,
    modifier: Modifier = Modifier,
    onOrderClick: () -> Unit
) {
    val cardBackground = Color(0xFF2D2D2D)
    val primaryBlue = Color(0xFF007AFF)
    
    // Color variations for different order types
    val cardColors = listOf(
        Color(0xFF2D3748), // Dark blue-gray
        Color(0xFF4A2C2A), // Dark red-gray
        Color(0xFF4A3C2A), // Dark orange-gray
        Color(0xFF4A4A2A), // Dark yellow-gray
    )
    val cardColor = cardColors[order.orderNumber.hashCode() % cardColors.size]
    
    Card(
        onClick = onOrderClick,
        modifier = modifier.height(320.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Vehicle and order details
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🚛", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Vehicle: ${order.vehicleNumber}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                        color = Color.White
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("⏰", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "12:00 pm - 06:00 pm",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                        color = Color.White
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("📍", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Region: ${order.regionName}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                        color = Color.White
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("📦", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Product: ${order.productName}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                        color = Color.White
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("💰", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Unit Price: ₹${order.productUnitPrice}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                        color = Color.White
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🔢", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Quantity: ${order.productQuant}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                        color = Color.White
                    )
                }
                
                // Payment method with color coding
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("💳", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Payment: ",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                        color = Color.White
                    )
                    Text(
                        text = order.toAccount,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = when (order.toAccount.uppercase()) {
                            "CASH" -> Color(0xFF4CAF50) // Green
                            "CREDIT" -> Color(0xFF2196F3) // Blue
                            else -> Color(0xFFFF9800) // Orange
                        }
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("💵", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Total: ₹${String.format("%.2f", order.total)}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("📄", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DM No: #${order.orderNumber}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                        color = Color.White
                    )
                }
            }
            
            // Customer details
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("👤", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = order.customerName,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                    Text(
                        text = order.customerPhone,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
            
            // Action buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { /* Print DM action */ },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A3A3A)),
                    modifier = Modifier.weight(1f).height(40.dp)
                ) {
                    Text(
                        text = "🖨️ Print DM",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
                
                Button(
                    onClick = { /* Generate/Cancel DM action */ },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                    modifier = Modifier.weight(1f).height(40.dp)
                ) {
                    Text(
                        text = if (order.dispatchStatus) "❌ Cancel DM" else "✅ Generate DM",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrderCardWithFocus(
    order: Order,
    modifier: Modifier = Modifier,
    onOrderClick: () -> Unit
) {
    Card(
        onClick = onOrderClick,
        modifier = modifier.height(200.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Order #${order.orderNumber}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )

                OrderStatusChip(status = order.orderStatus)
            }

            // Customer info
            Text(
                text = order.customerName,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = order.customerPhone,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 18.sp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Qty: ${order.totalQuantity}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                Text(
                    text = "₹${String.format("%.2f", order.totalValue)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrderStatusChip(
    status: String
) {
    val statusDisplay = when (status.lowercase()) {
        "pending" -> "Pending"
        "confirmed" -> "Confirmed"
        "processing" -> "Processing"
        "shipped" -> "Shipped"
        "delivered" -> "Delivered"
        "cancelled" -> "Cancelled"
        else -> status.replaceFirstChar { it.uppercase() }
    }
    val backgroundColor = when (status.lowercase()) {
        "pending" -> Color(0xFFFF9800) // Orange
        "confirmed" -> Color(0xFF2196F3) // Blue
        "processing" -> Color(0xFF9C27B0) // Purple
        "shipped" -> Color(0xFF3F51B5) // Indigo
        "delivered" -> Color(0xFF4CAF50) // Green
        "cancelled" -> Color(0xFFF44336) // Red
        else -> Color(0xFF607D8B) // Grey
    }
    val contentColor = Color.White

    Card(
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        modifier = Modifier.wrapContentSize()
    ) {
        Text(
            text = statusDisplay,
            color = contentColor,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ErrorCard(
    errorMessage: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Error",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 24.sp),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            Button(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(60.dp)
                    .buttonFocusable()
            ) {
                Text("Retry", fontSize = 24.sp)
            }
        }
    }
}