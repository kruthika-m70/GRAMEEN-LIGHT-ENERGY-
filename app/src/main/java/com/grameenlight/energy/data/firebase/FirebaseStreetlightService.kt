package com.grameenlight.energy.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.grameenlight.energy.model.Complaint
import com.grameenlight.energy.model.ComplaintStatus
import com.grameenlight.energy.model.IssueType
import kotlinx.coroutines.tasks.await

class FirebaseStreetlightService(
    private val firestore: FirebaseFirestore = Firebase.firestore
) {
    suspend fun submitComplaint(complaint: Complaint) {
        firestore.collection(COMPLAINTS)
            .document(complaint.complaintId)
            .set(complaint.toFirestoreMap())
            .await()
    }

    suspend fun fetchComplaints(): List<Complaint> {
        return firestore.collection(COMPLAINTS)
            .orderBy("timestamp")
            .get()
            .await()
            .documents
            .mapNotNull { it.data?.toComplaint() }
            .sortedByDescending { it.timestamp }
    }

    private fun Complaint.toFirestoreMap(): Map<String, Any> = mapOf(
        "complaintId" to complaintId,
        "poleId" to poleId,
        "issueType" to issueType.name,
        "issueTypeLabel" to issueType.label,
        "status" to status.name,
        "timestamp" to timestamp,
        "description" to description
    )

    private fun Map<String, Any>.toComplaint(): Complaint? {
        val complaintId = this["complaintId"] as? String ?: return null
        val poleId = this["poleId"] as? String ?: return null
        val issueType = (this["issueType"] as? String)?.let { IssueType.valueOf(it) } ?: return null
        val status = (this["status"] as? String)?.let { ComplaintStatus.valueOf(it) } ?: ComplaintStatus.Pending
        val timestamp = (this["timestamp"] as? Number)?.toLong() ?: System.currentTimeMillis()
        val description = this["description"] as? String ?: ""

        return Complaint(
            complaintId = complaintId,
            poleId = poleId,
            issueType = issueType,
            status = status,
            timestamp = timestamp,
            description = description,
            synced = true
        )
    }

    companion object {
        private const val COMPLAINTS = "complaints"
        const val POLES = "poles"
        const val USERS = "users"
    }
}
