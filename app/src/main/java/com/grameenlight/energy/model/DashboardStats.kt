package com.grameenlight.energy.model

data class DashboardStats(
    val totalPoles: Int = 0,
    val workingPoles: Int = 0,
    val faultyPoles: Int = 0,
    val energySavedKwh: Int = 0,
    val reportsThisMonth: Int = 0,
    val daytimeWastagePrevented: Int = 0,
    val repairedPoles: Int = 0
)
