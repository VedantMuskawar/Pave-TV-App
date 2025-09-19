package com.pave.tvdashboard

/**
 * Data class representing a membership document from Firestore
 */
data class Membership(
    val id: String = "", // Document ID
    val userID: String = "",
    val orgName: String = "",
    val orgID: String = "",
    val memberName: String = "",
    val memberPhoneNumber: String = "",
    val role: Int = 0, // 0 = Admin, 1 = Manager
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
