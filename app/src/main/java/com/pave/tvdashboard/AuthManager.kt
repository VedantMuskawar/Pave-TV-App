package com.pave.tvdashboard

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.TimeUnit

/**
 * Manages Firebase Phone Authentication and user session
 */
class AuthManager(private val context: Context) {

    companion object {
        private const val TAG = "AuthManager"
    }

    private val auth = FirebaseAuth.getInstance()
    private val prefs: SharedPreferences = context.getSharedPreferences("auth_session", Context.MODE_PRIVATE)

    // State flows for UI updates
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _verificationId = MutableStateFlow<String?>(null)
    val verificationId: StateFlow<String?> = _verificationId.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Replace with your actual phone number verification callback
    private val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            _isLoading.value = false
            signInWithCredential(credential)
        }

        override fun onVerificationFailed(e: FirebaseException) {
            _isLoading.value = false
            _errorMessage.value = "Verification failed: ${e.message}"
            _authState.value = AuthState.Error
        }

        override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
            _isLoading.value = false
            _verificationId.value = verificationId
            _authState.value = AuthState.CodeSent
        }
    }

    /**
     * Send OTP to phone number (automatically adds Indian country code +91)
     */
    fun sendOTP(phoneNumber: String) {
        _isLoading.value = true
        _errorMessage.value = null

        try {
            // Automatically prepend Indian country code (+91)
            val fullPhoneNumber = if (phoneNumber.startsWith("+91")) {
                phoneNumber
            } else {
                "+91$phoneNumber"
            }
            
            Log.d(TAG, "Sending OTP to: $fullPhoneNumber")
            
            val options = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(fullPhoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setCallbacks(callbacks)
                .build()

            PhoneAuthProvider.verifyPhoneNumber(options)
        } catch (e: Exception) {
            _isLoading.value = false
            _errorMessage.value = "Failed to send OTP: ${e.message}"
            _authState.value = AuthState.Error
        }
    }

    /**
     * Verify OTP code
     */
    fun verifyOTP(code: String) {
        val verificationId = _verificationId.value
        if (verificationId != null) {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val credential = PhoneAuthProvider.getCredential(verificationId, code)
                signInWithCredential(credential)
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = "Failed to verify OTP: ${e.message}"
                _authState.value = AuthState.Error
            }
        } else {
            _errorMessage.value = "No verification ID available. Please try sending OTP again."
            _authState.value = AuthState.Error
        }
    }

    /**
     * Sign in with phone credential
     */
    private fun signInWithCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                _isLoading.value = false
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        saveUserSession(user.uid)
                        _authState.value = AuthState.Success
                    }
                } else {
                    _errorMessage.value = task.exception?.message ?: "Sign in failed"
                    _authState.value = AuthState.Error
                }
            }
    }

    /**
     * Debug: Sign in as test user (only for DEBUG builds)
     * 
     * Note: For better testing, use Firebase Test Phone Numbers instead:
     * 1. Go to Firebase Console → Authentication → Sign-in method → Phone
     * 2. Add test phone numbers (e.g., +91 9876543210 with code 123456)
     * 3. Use the test phone number in the login screen instead of this debug button
     */
    fun signInAsTestUser() {
        _isLoading.value = true
        _errorMessage.value = null

        // Simulate successful authentication for testing
        // In production, this should be removed or properly secured
        saveUserSession("test_user_debug")
        _isLoading.value = false
        _authState.value = AuthState.Success
        Log.d("AuthManager", "Signed in as test user for debugging. Consider using Firebase Test Phone Numbers for better testing.")
    }

    /**
     * Save user session
     */
    private fun saveUserSession(userId: String) {
        prefs.edit()
            .putString("user_id", userId)
            .putBoolean("is_logged_in", true)
            .apply()
    }

    /**
     * Check if user is already logged in
     */
    fun isUserLoggedIn(): Boolean {
        return prefs.getBoolean("is_logged_in", false)
    }

    /**
     * Get current user ID
     */
    fun getCurrentUserId(): String? {
        return prefs.getString("user_id", null)
    }

    /**
     * Sign out user
     */
    fun signOut() {
        auth.signOut()
        prefs.edit()
            .remove("user_id")
            .putBoolean("is_logged_in", false)
            .apply()
        _authState.value = AuthState.Idle
    }

    /**
     * Reset auth state
     */
    fun resetAuthState() {
        _authState.value = AuthState.Idle
        _errorMessage.value = null
        _verificationId.value = null
    }
}

/**
 * Authentication states
 */
sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object CodeSent : AuthState()
    object Success : AuthState()
    object Error : AuthState()
}