package com.grameenlight.energy.model

data class Pole(
    val poleId: String,
    val number: Int,
    val ward: String,
    val status: PoleStatus,
    val lastChecked: Long = System.currentTimeMillis()
)

enum class PoleStatus(val label: String) {
    Working("Working"),
    Fused("Fused"),
    BurningInDay("Burning in Day"),
    CompletelyOff("Completely OFF")
}

enum class IssueType(val label: String) {
    Working("Working"),
    Fused("Fused"),
    BurningInDay("Burning in Day"),
    CompletelyOff("Completely OFF")
}
