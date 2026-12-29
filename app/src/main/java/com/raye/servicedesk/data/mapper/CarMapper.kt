package com.raye.servicedesk.data.mapper

import com.raye.servicedesk.data.local.entity.CarEntity
import com.raye.servicedesk.domain.model.AdditionalWork
import com.raye.servicedesk.domain.model.CustomerType
import com.raye.servicedesk.domain.model.FuelLevel
import com.raye.servicedesk.domain.model.JobType
import com.raye.servicedesk.domain.model.PaymentMode
import com.raye.servicedesk.domain.model.PlaceMove
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.model.WorkflowSteps
import com.raye.servicedesk.domain.model.WorkshopPlace
import kotlinx.serialization.json.Json

object CarMapper {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun toDomain(entity: CarEntity): ServiceCar {
        val addl = runCatching {
            json.decodeFromString<List<AdditionalWork>>(entity.additionalWorkJson)
        }.getOrDefault(emptyList())
        val moves = runCatching {
            json.decodeFromString<List<PlaceMove>>(entity.locationHistoryJson)
        }.getOrDefault(emptyList())

        return ServiceCar(
            id = entity.id,
            visitId = entity.visitId,
            plate = entity.plate,
            entryDate = entity.entryDate,
            timeIn = entity.timeIn,
            type = JobType.fromCode(entity.typeCode),
            customerType = CustomerType.fromCode(entity.customerTypeCode),
            customerName = entity.customerName,
            phone = entity.phone,
            driverName = entity.driverName,
            driverPhone = entity.driverPhone,
            isCustomerWaiting = entity.isCustomerWaiting,
            jobCardNo = entity.jobCardNo,
            promisedAt = entity.promisedAt,
            brand = entity.brand,
            model = entity.model,
            colour = entity.colour,
            odometerKm = entity.odometerKm,
            fuelLevel = FuelLevel.fromCode(entity.fuelLevelCode),
            estimatedAmount = entity.estimatedAmount,
            finalAmount = entity.finalAmount,
            paymentMode = PaymentMode.fromCode(entity.paymentModeCode),
            place = WorkshopPlace.fromCode(entity.placeCode),
            additionalWork = addl,
            note = entity.note,
            steps = WorkflowSteps(
                inv = entity.stepInv,
                jc = entity.stepJc,
                fi = entity.stepFi,
                close = entity.stepClose,
                hand = entity.stepHand,
                acc = entity.stepAcc
            ),
            updatedAt = entity.updatedAt,
            placeChangedAt = entity.placeChangedAt,
            locationHistory = moves,
            isSample = entity.isSample,
            isImported = entity.isImported
        )
    }

    fun toEntity(car: ServiceCar): CarEntity = CarEntity(
        id = car.id,
        visitId = car.visitId,
        plate = car.plate,
        entryDate = car.entryDate,
        timeIn = car.timeIn,
        typeCode = car.type.code,
        customerTypeCode = car.customerType.code,
        customerName = car.customerName,
        phone = car.phone,
        driverName = car.driverName,
        driverPhone = car.driverPhone,
        isCustomerWaiting = car.isCustomerWaiting,
        jobCardNo = car.jobCardNo,
        promisedAt = car.promisedAt,
        brand = car.brand,
        model = car.model,
        colour = car.colour,
        odometerKm = car.odometerKm,
        fuelLevelCode = car.fuelLevel.code,
        estimatedAmount = car.estimatedAmount,
        finalAmount = car.finalAmount,
        paymentModeCode = car.paymentMode.code,
        placeCode = car.place?.code,
        additionalWorkJson = json.encodeToString(car.additionalWork),
        note = car.note,
        stepInv = car.steps.inv,
        stepJc = car.steps.jc,
        stepFi = car.steps.fi,
        stepClose = car.steps.close,
        stepHand = car.steps.hand,
        stepAcc = car.steps.acc,
        updatedAt = car.updatedAt,
        placeChangedAt = car.placeChangedAt,
        locationHistoryJson = json.encodeToString(car.locationHistory),
        isSample = car.isSample,
        isImported = car.isImported
    )
}
