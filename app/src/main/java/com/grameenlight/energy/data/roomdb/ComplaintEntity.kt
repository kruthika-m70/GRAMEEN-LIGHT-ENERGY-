package com.grameenlight.energy.data.roomdb

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.grameenlight.energy.model.Complaint
import com.grameenlight.energy.model.ComplaintStatus
import com.grameenlight.energy.model.IssueType

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey val complaintId: String,
    val poleId: String,
    val issueType: String,
    val status: String,
    val timestamp: Long,
    val description: String,
    val synced: Boolean
)

fun ComplaintEntity.toModel() = Complaint(
    complaintId = complaintId,
    poleId = poleId,
    issueType = IssueType.valueOf(issueType),
    status = ComplaintStatus.valueOf(status),
    timestamp = timestamp,
    description = description,
    synced = synced
)

fun Complaint.toEntity() = ComplaintEntity(
    complaintId = complaintId,
    poleId = poleId,
    issueType = issueType.name,
    status = status.name,
    timestamp = timestamp,
    description = description,
    synced = synced
)
