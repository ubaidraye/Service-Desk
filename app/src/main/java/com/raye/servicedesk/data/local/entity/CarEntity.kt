package com.raye.servicedesk.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "service_cars")
data class CarEntity(
    @PrimaryKey val id: String,
    val visitId: String,
    val plate: String,
    val entryDate: String,
    val timeIn: Long,
    val typeCode: String,
    val customerTypeCode: String,
    val customerName: String,
    val phone: String,
    val driverName: String = "",
    val driverPhone: String = "",
    val isCustomerWaiting: Boolean = false,
    val jobCardNo: String,
    val promisedAt: Long?,
    val brand: String = "Honda",
    val model: String,
    val colour: String,
    val odometerKm: Int?,
    val fuelLevelCode: String,
    val estimatedAmount: Double?,
    val finalAmount: Double?,
    val paymentModeCode: String,
    val placeCode: String?,
    val additionalWorkJson: String,
    val note: String,
    val stepInv: Long?,
    val stepJc: Long?,
    val stepFi: Long?,
    val stepClose: Long?,
    val stepHand: Long?,
    val stepAcc: Long?,
    val updatedAt: Long,
    val placeChangedAt: Long,
    val locationHistoryJson: String,
    val isSample: Boolean,
    val isImported: Boolean
)
