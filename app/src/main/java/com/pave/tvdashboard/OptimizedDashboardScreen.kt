package com.pave.tvdashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

/**
 * Optimized Dashboard Screen with Top-Notch UI Design
 * High performance with modern Material 3 design
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptimizedDashboardScreen(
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

    // Focus management - create focus requesters only when needed
    val firstOrderFocusRequester = remember { FocusRequester() }

    // Load data when organization changes
    LaunchedEffect(currentOrgId) {
        if (currentOrgId != null) {
            coroutineScope.launch {
                // Fetch today's orders specifically
                summaryRepository.fetchTodaysSummary()
            }
        }
    }

    // Request initial focus safely
    LaunchedEffect(orders.isNotEmpty()) {
        if (orders.isNotEmpty()) {
            kotlinx.coroutines.delay(300) // Wait for composition
            try {
                firstOrderFocusRequester.requestFocus()
            } catch (e: Exception) {
                // Silently handle focus failures
            }
        }
    }

    // Modern color scheme
    val darkBackground = Color(0xFF0A0A0A)
    val cardBackground = Color(0xFF1C1C1E)
    val primaryBlue = Color(0xFF007AFF)
    val accentBlue = Color(0xFF5AC8FA)
    val successGreen = Color(0xFF34C759)
    val warningOrange = Color(0xFFFF9500)
    val errorRed = Color(0xFFFF3B30)
    val surfaceGray = Color(0xFF2C2C2E)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(darkBackground, Color(0xFF1A1A1A))
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
                // Compact Top Navigation
                CompactTopNavigation(
                    currentOrgName = currentOrgName,
                    onSignOut = {
                        authManager.signOut()
                        membershipRepository.clearSelectedOrganization()
                        onNavigateToLogin()
                    }
                )

                // Main Content with minimal padding
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    // Compact Page Header
                    CompactPageHeader()

                    Spacer(modifier = Modifier.height(8.dp))

                // Content based on state
                when {
                    isLoadingOrders -> {
                        LoadingState()
                    }
                    errorMessage != null -> {
                        ModernErrorCard(errorMessage = errorMessage!!) {
                            coroutineScope.launch { summaryRepository.fetchTodaysSummary() }
                        }
                    }
                    orders.isEmpty() -> {
                        EmptyState()
                    }
                    else -> {
                        // Optimized Orders Grid
                        OptimizedOrdersGrid(
                            orders = orders,
                            firstFocusRequester = firstOrderFocusRequester
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactTopNavigation(
    currentOrgName: String?,
    onSignOut: () -> Unit
) {
    val surfaceGray = Color(0xFF2C2C2E)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = surfaceGray,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp), // Further reduced padding
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Compact App Title
            Text(
                text = "Pave TV",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp, // Reduced font size
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )

            // Right: Compact User Profile
            CompactUserProfileSection(
                orgName = currentOrgName,
                onSignOut = onSignOut
            )
        }
    }
}

@Composable
private fun NavigationItem(
    text: String,
    isSelected: Boolean
) {
    val primaryBlue = Color(0xFF007AFF)
    val surfaceGray = Color(0xFF2C2C2E)

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) primaryBlue else Color.Transparent,
        modifier = Modifier
            .padding(vertical = 4.dp)
            .focusable()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            ),
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun CompactUserProfileSection(
    orgName: String?,
    onSignOut: () -> Unit
) {
    val primaryBlue = Color(0xFF007AFF)
    val signOutFocusRequester = remember { FocusRequester() }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Compact Organization Info
        Text(
            text = orgName ?: "Org",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp, // Reduced font size
                fontWeight = FontWeight.Medium
            ),
            color = Color.White
        )

        // Compact Sign Out Button
        Surface(
            onClick = onSignOut,
            shape = RoundedCornerShape(6.dp),
            color = Color.Transparent,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
            modifier = Modifier
                .focusable()
                .focusRequester(signOutFocusRequester)
        ) {
            Text(
                text = "Logout",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp, // Reduced font size
                    fontWeight = FontWeight.Medium
                ),
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp) // Reduced padding
            )
        }
    }
}

@Composable
private fun CompactPageHeader() {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Compact Icon
        Text(
            text = "📅",
            fontSize = 20.sp // Reduced size
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = "Today's Orders",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 24.sp, // Reduced font size
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
            Text(
                text = "${java.text.SimpleDateFormat("MMM dd, yyyy").format(java.util.Date())}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp // Reduced font size
                ),
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun ModernVehicleFilters() {
    val primaryBlue = Color(0xFF007AFF)
    val surfaceGray = Color(0xFF2C2C2E)
    
    var selectedVehicle by remember { mutableStateOf("All Vehicles") }
    
    val vehicles = listOf(
        "All Vehicles", "MH34 AB8930", "MH34 AV2039", "MH34 CD5678", "MH34 EF9012"
    )
    
    Column {
        Text(
            text = "Filter by Vehicle",
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            ),
            color = Color.White,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            vehicles.forEach { vehicle ->
                ModernFilterButton(
                    text = vehicle,
                    isSelected = selectedVehicle == vehicle,
                    onClick = { selectedVehicle = vehicle }
                )
            }
        }
    }
}

@Composable
private fun ModernFilterButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val primaryBlue = Color(0xFF007AFF)
    val surfaceGray = Color(0xFF2C2C2E)
    val focusRequester = remember { FocusRequester() }
    
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    
    val animatedScale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = tween(durationMillis = 200),
        label = "filter_scale"
    )
    
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) primaryBlue else surfaceGray,
        modifier = Modifier
            .scale(animatedScale)
            .focusable(
                interactionSource = interactionSource
            )
            .focusRequester(focusRequester)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "🚛",
                fontSize = 16.sp,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun LoadingState() {
    val primaryBlue = Color(0xFF007AFF)
    
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = primaryBlue,
                strokeWidth = 4.dp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Loading orders...",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp
                ),
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "📦",
                fontSize = 64.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Text(
                text = "No orders found",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Orders scheduled for delivery today will appear here",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp
                ),
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun OptimizedOrdersGrid(
    orders: List<Order>,
    firstFocusRequester: FocusRequester
) {
    val gridState = rememberLazyGridState()
    
    // Optimize focus management - only create focus requesters for visible items
    val focusRequesters = remember(orders.size) { 
        List(orders.size.coerceAtMost(20)) { 
            FocusRequester() 
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(5), // 5 columns for 5x4 grid (20 orders total)
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        // Performance optimizations
        userScrollEnabled = true,
        reverseLayout = false
    ) {
        itemsIndexed(
            items = orders.take(20), // Limit to 20 items for performance (5x4 grid)
            key = { _, order -> order.id } // Use stable keys for better performance
        ) { index, order ->
            NewOrderCard(
                order = order,
                modifier = Modifier
                    .modernCardFocusable(
                        focusRequester = if (index == 0) firstFocusRequester 
                        else if (index < focusRequesters.size) focusRequesters[index] 
                        else null
                    ),
                onOrderClick = {
                    // Handle order click
                    println("Order clicked: ${order.orderNumber}")
                }
            )
        }
    }
}

@Composable
private fun CompactOrderCard(
    order: Order,
    modifier: Modifier = Modifier,
    onOrderClick: () -> Unit
) {
    val cardBackground = Color(0xFF1C1C1E)
    val primaryBlue = Color(0xFF007AFF)
    val successGreen = Color(0xFF34C759)
    val warningOrange = Color(0xFFFF9500)
    val surfaceGray = Color(0xFF2C2C2E)

    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    
    val animatedScale by animateFloatAsState(
        targetValue = if (isFocused) 1.02f else 1f,
        animationSpec = tween(durationMillis = 200),
        label = "card_scale"
    )
    
    val animatedElevation by animateFloatAsState(
        targetValue = if (isFocused) 8f else 2f,
        animationSpec = tween(durationMillis = 200),
        label = "card_elevation"
    )

    Card(
        onClick = onOrderClick,
        modifier = modifier
            .scale(animatedScale)
            .shadow(animatedElevation.dp, RoundedCornerShape(12.dp))
            .focusable(interactionSource = interactionSource),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp), // Reduced padding
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Compact Header with vehicle and time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🚛 ${order.vehicleNumber}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 12.sp, // Reduced font size
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
                
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = primaryBlue.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "09:30",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 10.sp, // Reduced font size
                            fontWeight = FontWeight.Medium
                        ),
                        color = primaryBlue,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Compact Product info
            Text(
                text = "📦 ${order.productName}",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp, // Reduced font size
                    fontWeight = FontWeight.Medium
                ),
                color = Color.White,
                modifier = Modifier.padding(vertical = 2.dp)
            )

            // Compact Region
            Text(
                text = "📍 ${order.regionName}",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 10.sp // Reduced font size
                ),
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.padding(vertical = 1.dp)
            )

            // Payment method with color coding
            val paymentColor = when (order.toAccount.lowercase()) {
                "cash" -> successGreen
                "credit" -> primaryBlue
                else -> warningOrange
            }
            
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = paymentColor.copy(alpha = 0.2f),
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Text(
                    text = "💳 ${order.toAccount.uppercase()}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 9.sp, // Reduced font size
                        fontWeight = FontWeight.Medium
                    ),
                    color = paymentColor,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            // Compact Total amount
            Text(
                text = "₹${String.format("%.0f", order.total)}", // Removed decimal places
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp, // Reduced font size
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                modifier = Modifier.padding(vertical = 2.dp)
            )

            // Compact Customer info
            Text(
                text = "👤 ${order.clientName}",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 10.sp // Reduced font size
                ),
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 4.dp)
            )

            // Compact Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Print button
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = surfaceGray,
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp) // Reduced height
                        .focusable()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = "Print",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 9.sp, // Reduced font size
                                fontWeight = FontWeight.Medium
                            ),
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                // Generate button
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = primaryBlue.copy(alpha = 0.3f),
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp) // Reduced height
                        .focusable()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = "Gen",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 9.sp, // Reduced font size
                                fontWeight = FontWeight.Medium
                            ),
                            color = primaryBlue
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModernErrorCard(
    errorMessage: String,
    onRetry: () -> Unit
) {
    val errorRed = Color(0xFFFF3B30)
    val surfaceGray = Color(0xFF2C2C2E)
    val retryFocusRequester = remember { FocusRequester() }

    Surface(
        modifier = Modifier
            .fillMaxWidth(0.8f)
            .padding(32.dp),
        shape = RoundedCornerShape(16.dp),
        color = surfaceGray,
        border = androidx.compose.foundation.BorderStroke(1.dp, errorRed.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "⚠️",
                fontSize = 32.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            Text(
                text = "Error Loading Orders",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp
                ),
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 20.dp)
            )
            
            Surface(
                onClick = onRetry,
                shape = RoundedCornerShape(8.dp),
                color = errorRed.copy(alpha = 0.2f),
                modifier = Modifier
                    .focusable()
                    .focusRequester(retryFocusRequester)
            ) {
                Text(
                    text = "Retry",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = errorRed,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun Modifier.modernCardFocusable(
    focusRequester: FocusRequester? = null
): Modifier {
    return this.then(
        focusRequester?.let { requester ->
            Modifier.focusRequester(requester)
        } ?: Modifier
    )
}
