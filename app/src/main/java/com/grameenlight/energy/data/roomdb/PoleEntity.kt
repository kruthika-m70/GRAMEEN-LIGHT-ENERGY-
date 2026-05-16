package com.grameenlight.energy.data.roomdb

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.grameenlight.energy.model.Pole
import com.grameenlight.energy.model.PoleStatus

@Entity(tableName = "poles")
data class PoleEntity(
    @PrimaryKey val poleId: String,
    val number: Int,
    val ward: String,
    val status: String,
    val lastChecked: Long
)

fun PoleEntity.toModel() = Pole(
    poleId = poleId,
    number = number,
    ward = ward,
    status = PoleStatus.valueOf(status),
    lastChecked = lastChecked
)

fun Pole.toEntity() = PoleEntity(
    poleId = poleId,
    number = number,
    ward = ward,
    status = status.name,
    lastChecked = lastChecked
)
