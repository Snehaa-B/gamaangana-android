package com.gamaangana.models

data class MaintenanceItem(
    val id: Int,
    val itemName: String,
    val requiredFunds: Int,
    val collectedFunds: Int,
    val createdAt: String,
    val updatedAt: String
) {
    // Computed progress percentage — safe from division by zero
    val progressPercent: Int
        get() = if (requiredFunds > 0)
            ((collectedFunds.toFloat() / requiredFunds) * 100).toInt()
        else 0

    val isCompleted: Boolean
        get() = collectedFunds >= requiredFunds
}

data class MaintenanceStats(
    val totalRequired: Int,
    val totalCollected: Int,
    val percentage: Int
)

data class MaintenanceListResponse(
    val success: Boolean,
    val data: List<MaintenanceItem>,
    val stats: MaintenanceStats
)

data class AddFundsRequest(
    val amount: Int
)
