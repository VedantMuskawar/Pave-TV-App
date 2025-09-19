package com.pave.tvdashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
// import com.pave.tvdashboard.BuildConfig // TODO: Uncomment when BuildConfig is available

/**
 * TV-optimized Login Screen with Firebase Phone Authentication
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onNavigateToOrgSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val authManager = remember { AuthManager(context) }

    // Collect auth state
    val authState by authManager.authState.collectAsStateWithLifecycle()
    val isLoading by authManager.isLoading.collectAsStateWithLifecycle()
    val errorMessage by authManager.errorMessage.collectAsStateWithLifecycle()

    // Local state for UI
    var phoneNumber by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var showOtpScreen by remember { mutableStateOf(false) }

    // Handle authentication state changes
    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                onNavigateToOrgSelect()
            }
            is AuthState.CodeSent -> {
                showOtpScreen = true
            }
            else -> {
                // Handle other states if needed
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(64.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Title
        Text(
            text = "Welcome to Pave TV",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        if (showOtpScreen) {
            // OTP Verification Screen
            OTPVerificationScreen(
                otpCode = otpCode,
                onOtpCodeChange = { otpCode = it },
                isLoading = isLoading,
                errorMessage = errorMessage,
                onVerifyOTP = { authManager.verifyOTP(otpCode) },
                onBackToPhone = {
                    showOtpScreen = false
                    otpCode = ""
                    authManager.resetAuthState()
                }
            )
        } else {
            // Phone Number Input Screen
            PhoneInputScreen(
                phoneNumber = phoneNumber,
                onPhoneNumberChange = { phoneNumber = it },
                isLoading = isLoading,
                errorMessage = errorMessage,
                onSendOTP = { authManager.sendOTP(phoneNumber) }
            )
        }

        // Debug button (only show in DEBUG builds) - Replace BuildConfig.DEBUG with true for testing
        if (true) { // TODO: Replace with BuildConfig.DEBUG when BuildConfig is available
            Spacer(modifier = Modifier.height(48.dp))
            
            OutlinedButton(
                onClick = { authManager.signInAsTestUser() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                enabled = !isLoading
            ) {
                Text(
                    text = "Debug: Sign in as test user",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "For better testing, use your Firebase Test Phone Number:\n• Enter: 9999999999 (code: 123456)\n• App automatically adds +91 country code",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 18.sp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }

        // Loading indicator
        if (isLoading) {
            Spacer(modifier = Modifier.height(32.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(64.dp),
                strokeWidth = 6.dp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhoneInputScreen(
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    onSendOTP: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Sign in with your phone number",
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 28.sp),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 48.dp)
        )

        // Phone number input
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { newValue ->
                // Only allow digits and limit to 10 characters
                val filteredValue = newValue.filter { it.isDigit() }
                if (filteredValue.length <= 10) {
                    onPhoneNumberChange(filteredValue)
                }
            },
            label = { Text("Phone Number", fontSize = 24.sp) },
            placeholder = { Text("Enter your 10-digit phone number", fontSize = 20.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            enabled = !isLoading,
            leadingIcon = {
                Text(
                    text = "+91",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 24.sp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
        )
        
        // Phone number helper text
        Text(
            text = "${phoneNumber.length}/10 digits",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 16.sp),
            color = if (phoneNumber.length == 10) 
                MaterialTheme.colorScheme.primary 
            else 
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Error message
        if (errorMessage != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 20.sp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(24.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Send OTP button
        Button(
            onClick = onSendOTP,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            enabled = phoneNumber.length == 10 && !isLoading
        ) {
            Text(
                text = "Send OTP",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OTPVerificationScreen(
    otpCode: String,
    onOtpCodeChange: (String) -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    onVerifyOTP: () -> Unit,
    onBackToPhone: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Enter Verification Code",
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 28.sp),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Text(
            text = "Please check your phone for the SMS with the verification code",
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 20.sp),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 48.dp)
        )

        // OTP input
        OutlinedTextField(
            value = otpCode,
            onValueChange = { newValue ->
                // Only allow numeric input and limit to 6 digits
                if (newValue.length <= 6 && newValue.all { it.isDigit() }) {
                    onOtpCodeChange(newValue)
                }
            },
            label = { Text("Verification Code", fontSize = 24.sp) },
            placeholder = { Text("Enter 6-digit code", fontSize = 20.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            enabled = !isLoading
        )

        // Error message
        if (errorMessage != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 20.sp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(24.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Verify button
        Button(
            onClick = onVerifyOTP,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            enabled = otpCode.length == 6 && !isLoading
        ) {
            Text(
                text = if (otpCode.length < 6) "Enter 6-digit code (${otpCode.length}/6)" else "Verify Code",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Back to phone button
        OutlinedButton(
            onClick = onBackToPhone,
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            enabled = !isLoading
        ) {
            Text(
                text = "Change Number",
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}