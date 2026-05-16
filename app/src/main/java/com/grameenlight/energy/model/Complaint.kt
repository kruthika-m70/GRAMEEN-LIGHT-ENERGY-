package com.grameenlight.energy.model

data class Complaint(
    val complaintId: String,
    val poleId: String,
    val issueType: IssueType,
    val status: ComplaintStatus = ComplaintStatus.Pending,
    val timestamp: Long = System.currentTimeMillis(),
    val description: String = "",
    val synced: Boolean = false
)

enum class ComplaintStatus(val label: String) {
    Pending("Pending"),
    Assigned("Assigned"),
    Fixed("Fixed")
}
