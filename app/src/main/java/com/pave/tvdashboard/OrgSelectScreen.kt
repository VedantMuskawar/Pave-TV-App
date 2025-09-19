package com.pave.tvdashboard

import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

/**
 * TV-optimized Organization Selection Screen
 * Enhanced with D-pad navigation and focus management
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrgSelectScreen(
    onNavigateToDashboard: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val membershipRepository = remember { MembershipRepository(context) }
    val authManager = remember { AuthManager(context) }
    val coroutineScope = rememberCoroutineScope()

    // Collect state from repository
    val memberships by membershipRepository.memberships.collectAsStateWithLifecycle()
    val isLoading by membershipRepository.isLoading.collectAsStateWithLifecycle()
    val errorMessage by membershipRepository.errorMessage.collectAsStateWithLifecycle()

    // Local state
    var isInitialLoad by remember { mutableStateOf(true) }

    // Focus management
    val initialFocusRequester = rememberFocusRequester()
    val logoutButtonFocusRequester = remember { FocusRequester() }

    // Load memberships on first composition
    LaunchedEffect(isInitialLoad) {
        if (isInitialLoad) {
            val currentUserId = authManager.getCurrentUserId()
            if (currentUserId != null) {
                coroutineScope.launch {
                    membershipRepository.fetchMembershipsForUser(currentUserId)
                }
            }
            isInitialLoad = false
        }
    }

    // Request initial focus on first organization card
    requestInitialFocus(initialFocusRequester, memberships.isNotEmpty())

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Logout button (top right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            OutlinedButton(
                onClick = {
                    authManager.signOut()
                    membershipRepository.clearSelectedOrganization()
                    onNavigateToLogin()
                },
                modifier = Modifier
                    .height(56.dp)
                    .buttonFocusable(logoutButtonFocusRequester),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.error)
            ) {
                Text(
                    text = "🚪 Logout",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Header
        Text(
            text = "Select Organization",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // User info
        val currentUserId = authManager.getCurrentUserId()
        if (currentUserId != null) {
            Text(
                text = "Signed in as: ${currentUserId.take(8)}...",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 20.sp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }

        // Content based on state
        when {
            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(64.dp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Loading organizations...",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 28.sp),
                    modifier = Modifier.padding(top = 24.dp)
                )
            }
            
            errorMessage != null -> {
                ErrorCard(
                    errorMessage = errorMessage!!,
                    onRetry = {
                        val userId = authManager.getCurrentUserId()
                        if (userId != null) {
                            coroutineScope.launch {
                                membershipRepository.fetchMembershipsForUser(userId)
                            }
                        }
                    }
                )
            }
            
            memberships.isEmpty() -> {
                Text(
                    text = "No organizations found",
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 32.sp),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(32.dp)
                )
                Text(
                    text = "Please contact your administrator to add you to an organization.",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 24.sp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            
            else -> {
                // Organization grid
                val focusRequesters = rememberFocusRequesters(memberships.size)
                
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 400.dp),
                    contentPadding = PaddingValues(24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(memberships) { membership ->
                        OrgCard(
                            membership = membership,
                            onClick = {
                                membershipRepository.saveSelectedOrganization(
                                    membership.orgID,
                                    membership.orgName
                                )
                                onNavigateToDashboard()
                            },
                            modifier = Modifier
                                .height(240.dp)
                                .orgCardFocusable(
                                    if (memberships.indexOf(membership) == 0) 
                                        initialFocusRequester 
                                    else 
                                        focusRequesters.getOrNull(memberships.indexOf(membership))
                                )
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrgCard(
    membership: Membership,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = membership.orgName,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "ID: ${membership.orgID}",
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 16.dp)
            )
            val roleText = when (membership.role) {
                0 -> "Admin"
                1 -> "Manager"
                else -> "Member"
            }
            Text(
                text = "Role: $roleText",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                ),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            )
        }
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
            .fillMaxWidth(0.8f)
            .padding(32.dp),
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