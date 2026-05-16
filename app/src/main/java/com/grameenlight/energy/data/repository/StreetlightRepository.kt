package com.grameenlight.energy.data.repository

import android.content.Context
import com.grameenlight.energy.data.firebase.FirebaseStreetlightService
import com.grameenlight.energy.data.roomdb.GrameenLightDatabase
import com.grameenlight.energy.data.roomdb.toEntity
import com.grameenlight.energy.data.roomdb.toModel
import com.grameenlight.energy.model.Complaint
import com.grameenlight.energy.model.ComplaintStatus
import com.grameenlight.energy.model.IssueType
import com.grameenlight.energy.model.Pole
import com.grameenlight.energy.model.PoleStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId

class StreetlightRepository(
    context: Context,
    private val firebaseProvider: () -> FirebaseStreetlightService = { FirebaseStreetlightService() }
) {
    private val database = GrameenLightDatabase.getDatabase(context)
    private val complaintDao = database.complaintDao()
    private val poleDao = database.poleDao()
    private val networkMonitor = NetworkMonitor(context)

    val complaints: Flow<List<Complaint>> = complaintDao.observeComplaints().map { rows ->
        rows.map { it.toModel() }
    }

    val poles: Flow<List<Pole>> = poleDao.observePoles().map { rows ->
        rows.map { it.toModel() }
    }

    suspend fun seedSampleDataIfNeeded() = withContext(Dispatchers.IO) {
        if (poleDao.poleCount() == 0) {
            poleDao.upsertPoles(samplePoles().map { it.toEntity() })
        }
        if (complaintDao.complaintCount() == 0) {
            complaintDao.upsertComplaints(sampleComplaints().map { it.toEntity() })
        }
    }

    suspend fun seedSamplePolesIfNeeded() = seedSampleDataIfNeeded()

    suspend fun submitComplaint(
        poleId: String,
        issueType: IssueType,
        description: String
    ): Result<Complaint> = withContext(Dispatchers.IO) {
        val complaint = Complaint(
            complaintId = generateComplaintId(),
            poleId = poleId,
            issueType = issueType,
            status = ComplaintStatus.Pending,
            description = description.trim(),
            synced = false
        )

        var savedComplaint = complaint
        if (networkMonitor.isOnline()) {
            runCatching {
                firebaseProvider().submitComplaint(complaint)
            }.onSuccess {
                savedComplaint = complaint.copy(synced = true)
            }
        }

        complaintDao.upsertComplaint(savedComplaint.toEntity())
        updatePoleStatusFromIssue(poleId, issueType)
        Result.success(savedComplaint)
    }

    suspend fun refreshFromFirebase(): Result<Unit> = withContext(Dispatchers.IO) {
        if (!networkMonitor.isOnline()) return@withContext Result.failure(IllegalStateException("Offline"))

        runCatching {
            val remoteComplaints = firebaseProvider().fetchComplaints()
            complaintDao.upsertComplaints(remoteComplaints.map { it.toEntity() })
        }
    }

    suspend fun syncOfflineComplaints(): Result<Int> = withContext(Dispatchers.IO) {
        if (!networkMonitor.isOnline()) return@withContext Result.failure(IllegalStateException("Offline"))

        runCatching {
            var syncedCount = 0
            complaintDao.unsyncedComplaints().forEach { entity ->
                firebaseProvider().submitComplaint(entity.toModel())
                complaintDao.markSynced(entity.complaintId)
                syncedCount++
            }
            syncedCount
        }
    }

    private suspend fun updatePoleStatusFromIssue(poleId: String, issueType: IssueType) {
        val status = when (issueType) {
            IssueType.Working -> PoleStatus.Working
            IssueType.Fused -> PoleStatus.Fused
            IssueType.BurningInDay -> PoleStatus.BurningInDay
            IssueType.CompletelyOff -> PoleStatus.CompletelyOff
        }
        val existing = samplePoles().firstOrNull { it.poleId == poleId }
        val number = existing?.number ?: poleId.removePrefix("P-").toIntOrNull() ?: 0
        val ward = existing?.ward ?: "Ward 1"
        poleDao.upsertPole(
            Pole(
                poleId = poleId,
                number = number,
                ward = ward,
                status = status,
                lastChecked = System.currentTimeMillis()
            ).toEntity()
        )
    }

    private fun generateComplaintId(): String {
        val timestamp = System.currentTimeMillis().toString().takeLast(8)
        val random = (1000..9999).random()
        return "GL-$timestamp-$random"
    }

    private fun samplePoles(): List<Pole> {
        val now = System.currentTimeMillis()
        return (1..24).map { index ->
            val status = when (index) {
                4, 17 -> PoleStatus.Fused
                9, 14, 22 -> PoleStatus.BurningInDay
                12 -> PoleStatus.CompletelyOff
                else -> PoleStatus.Working
            }
            Pole(
                poleId = "P-${index.toString().padStart(2, '0')}",
                number = index,
                ward = "Ward ${((index - 1) / 8) + 1}",
                status = status,
                lastChecked = now - (index * 3_600_000L)
            )
        }
    }

    private fun sampleComplaints(): List<Complaint> {
        val now = System.currentTimeMillis()
        return listOf(
            Complaint(
                complaintId = "GL-DEMO-1001",
                poleId = "P-04",
                issueType = IssueType.Fused,
                status = ComplaintStatus.Assigned,
                timestamp = now - 86_400_000L,
                description = "Bulb fused near the primary school road.",
                synced = true
            ),
            Complaint(
                complaintId = "GL-DEMO-1002",
                poleId = "P-09",
                issueType = IssueType.BurningInDay,
                status = ComplaintStatus.Pending,
                timestamp = now - 43_200_000L,
                description = "Light remains on after sunrise.",
                synced = true
            ),
            Complaint(
                complaintId = "GL-DEMO-1003",
                poleId = "P-12",
                issueType = IssueType.CompletelyOff,
                status = ComplaintStatus.Fixed,
                timestamp = now - 172_800_000L,
                description = "Pole repaired after ward inspection.",
                synced = true
            )
        )
    }

    companion object {
        fun monthStartMillis(): Long {
            return LocalDate.now()
                .withDayOfMonth(1)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }
    }
}
