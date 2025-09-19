package com.pave.tvdashboard

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Repository for managing membership data from Firestore
 */
class MembershipRepository(private val context: Context) {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val prefs: SharedPreferences = context.getSharedPreferences("app_session", Context.MODE_PRIVATE)

    // State flows for UI updates
    private val _memberships = MutableStateFlow<List<Membership>>(emptyList())
    val memberships: StateFlow<List<Membership>> = _memberships.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    companion object {
        private const val TAG = "MembershipRepository"
        private const val COLLECTION_MEMBERSHIP = "MEMBERSHIP"
    }

    /**
     * Fetch memberships for the current authenticated user
     */
    suspend fun fetchMembershipsForUser(userId: String? = null): List<Membership> {
        val currentUserId = userId ?: auth.currentUser?.uid
        if (currentUserId == null) {
            Log.e(TAG, "No authenticated user found")
            throw Exception("No authenticated user found. Please sign in first.")
        }

        return try {
            _isLoading.value = true
            _errorMessage.value = null
            Log.d(TAG, "Fetching memberships for user: $currentUserId")

            val querySnapshot = firestore
                .collection(COLLECTION_MEMBERSHIP)
                .whereEqualTo("userID", currentUserId)
                .get()
                .await()

            val memberships = querySnapshot.documents.mapNotNull { document ->
                try {
                    val data = document.data
                    if (data != null) {
                        // Handle nested 'member' structure
                        val memberData = data["member"] as? Map<String, Any>
                        
                        Membership(
                            id = document.id,
                            userID = data["userID"] as? String ?: "",
                            orgName = data["orgName"] as? String ?: "",
                            orgID = data["orgID"] as? String ?: "",
                            memberName = memberData?.get("name") as? String ?: "",
                            memberPhoneNumber = memberData?.get("phoneNumber") as? String ?: "",
                            role = (memberData?.get("role") as? Number)?.toInt() ?: (data["role"] as? Number)?.toInt() ?: 0,
                            isActive = true, // Default to true since the document exists
                            createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                            updatedAt = (data["updatedAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                        )
                    } else {
                        Log.w(TAG, "Document ${document.id} has null data")
                        null
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing document ${document.id}: ${e.message}")
                    null
                }
            }

            Log.d(TAG, "Successfully fetched ${memberships.size} memberships")
            _memberships.value = memberships
            _isLoading.value = false
            
            memberships
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching memberships: ${e.message}")
            _errorMessage.value = "Error loading organizations: ${e.message}"
            _isLoading.value = false
            emptyList()
        }
    }

    /**
     * Save selected organization to SharedPreferences
     */
    fun saveSelectedOrganization(orgID: String, orgName: String) {
        prefs.edit()
            .putString("currentOrgId", orgID)
            .putString("currentOrgName", orgName)
            .putBoolean("hasSelectedOrg", true)
            .apply()
        
        Log.d(TAG, "Saved selected organization: $orgName ($orgID)")
    }

    /**
     * Get current selected organization
     */
    fun getCurrentOrganization(): Pair<String?, String?> {
        val orgId = prefs.getString("currentOrgId", null)
        val orgName = prefs.getString("currentOrgName", null)
        return Pair(orgId, orgName)
    }

    /**
     * Check if user has selected an organization
     */
    fun hasSelectedOrganization(): Boolean {
        return prefs.getBoolean("hasSelectedOrg", false)
    }

    /**
     * Clear selected organization
     */
    fun clearSelectedOrganization() {
        prefs.edit()
            .remove("currentOrgId")
            .remove("currentOrgName")
            .putBoolean("hasSelectedOrg", false)
            .apply()
        
        Log.d(TAG, "Cleared selected organization")
    }

    /**
     * Get role display name
     */
    fun getRoleDisplayName(role: Int): String {
        return when (role) {
            0 -> "Admin"
            1 -> "Manager"
            else -> "Member"
        }
    }
}