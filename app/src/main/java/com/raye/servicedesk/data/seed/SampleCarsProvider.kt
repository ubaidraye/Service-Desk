package com.raye.servicedesk.data.seed

import com.raye.servicedesk.domain.model.AdditionalWork
import com.raye.servicedesk.domain.model.AdditionalWorkStatus
import com.raye.servicedesk.domain.model.CustomerType
import com.raye.servicedesk.domain.model.FuelLevel
import com.raye.servicedesk.domain.model.JobType
import com.raye.servicedesk.domain.model.PaymentMode
import com.raye.servicedesk.domain.model.PlaceMove
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.model.WorkflowSteps
import com.raye.servicedesk.domain.model.WorkshopPlace
import com.raye.servicedesk.domain.util.TimeFormatter
import java.util.UUID

object SampleCarsProvider {
    fun buildSamples(nowMillis: Long = System.currentTimeMillis()): List<ServiceCar> {
        val today = TimeFormatter.todayKey(nowMillis)
        val startOfToday = java.util.Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        fun minsAgo(m: Long): Long = maxOf(nowMillis - m * 60_000L, startOfToday + 1_000L)
        fun minsFromNow(m: Long): Long = nowMillis + m * 60_000L

        val prefix = TimeFormatter.visitIdDatePrefix(today)

        val raw = listOf(
            ServiceCar(
                id = UUID.randomUUID().toString(),
                visitId = "",
                plate = "MH12DE7733",
                entryDate = today,
                timeIn = minsAgo(250),
                type = JobType.PAID,
                customerType = CustomerType.WALK_IN,
                customerName = "Rohan Kulkarni",
                phone = "9822011223",
                jobCardNo = "4511",
                promisedAt = minsFromNow(45),
                model = "City",
                colour = "Platinum White Pearl",
                odometerKm = 34210,
                fuelLevel = FuelLevel.HALF,
                estimatedAmount = 8450.0,
                place = WorkshopPlace.DRY,
                steps = WorkflowSteps(inv = minsAgo(245), jc = minsAgo(232), fi = minsAgo(25)),
                updatedAt = minsAgo(25),
                placeChangedAt = minsAgo(15),
                locationHistory = listOf(
                    PlaceMove(WorkshopPlace.G, minsAgo(250)),
                    PlaceMove(WorkshopPlace.UP, minsAgo(210)),
                    PlaceMove(WorkshopPlace.FI, minsAgo(35)),
                    PlaceMove(WorkshopPlace.DRY, minsAgo(15))
                ),
                isSample = true
            ),
            ServiceCar(
                id = UUID.randomUUID().toString(),
                visitId = "",
                plate = "22BH4521AA",
                entryDate = today,
                timeIn = minsAgo(210),
                type = JobType.COUPON,
                customerType = CustomerType.PND,
                customerName = "Anand Verma",
                phone = "9822445566",
                driverName = "Mahesh",
                driverPhone = "9890123456",
                jobCardNo = "4514",
                promisedAt = minsFromNow(90),
                model = "Elevate",
                colour = "Obsidian Blue Pearl",
                odometerKm = 10450,
                fuelLevel = FuelLevel.THREE_QUARTER,
                estimatedAmount = 3200.0,
                place = WorkshopPlace.UP,
                additionalWork = listOf(
                    AdditionalWork(
                        id = "s-a1",
                        what = "Front brake pads",
                        status = AdditionalWorkStatus.FOUND,
                        updatedAt = minsAgo(12),
                        estimatedCost = 3850.0
                    )
                ),
                steps = WorkflowSteps(inv = minsAgo(205), jc = minsAgo(195)),
                updatedAt = minsAgo(12),
                placeChangedAt = minsAgo(150),
                locationHistory = listOf(PlaceMove(WorkshopPlace.UP, minsAgo(150))),
                isSample = true
            ),
            ServiceCar(
                id = UUID.randomUUID().toString(),
                visitId = "",
                plate = "MH12KT4521",
                entryDate = today,
                timeIn = minsAgo(180),
                type = JobType.PAID,
                customerType = CustomerType.WALK_IN,
                customerName = "Sneha Joshi",
                phone = "9765432109",
                jobCardNo = "4516",
                promisedAt = minsAgo(30), // late!
                model = "Amaze",
                colour = "Radiant Red Metallic",
                odometerKm = 22800,
                fuelLevel = FuelLevel.QUARTER,
                estimatedAmount = 5600.0,
                place = WorkshopPlace.UG,
                additionalWork = listOf(
                    AdditionalWork(
                        id = "s-a2",
                        what = "Wiper blades",
                        status = AdditionalWorkStatus.ASKED,
                        updatedAt = minsAgo(48),
                        estimatedCost = 1100.0
                    )
                ),
                steps = WorkflowSteps(inv = minsAgo(175), jc = minsAgo(165)),
                updatedAt = minsAgo(48),
                placeChangedAt = minsAgo(140),
                locationHistory = listOf(PlaceMove(WorkshopPlace.UG, minsAgo(140))),
                isSample = true
            ),
            ServiceCar(
                id = UUID.randomUUID().toString(),
                visitId = "",
                plate = "MH12ZX5566",
                entryDate = today,
                timeIn = minsAgo(160),
                type = JobType.COUPON,
                customerType = CustomerType.WALK_IN,
                customerName = "Vikram Deshmukh",
                phone = "9823098765",
                jobCardNo = "4517",
                promisedAt = minsFromNow(140),
                model = "City e:HEV",
                colour = "Lunar Silver Metallic",
                odometerKm = 18120,
                fuelLevel = FuelLevel.FULL,
                estimatedAmount = 6900.0,
                place = WorkshopPlace.G,
                additionalWork = listOf(
                    AdditionalWork(
                        id = "s-a3",
                        what = "Battery",
                        status = AdditionalWorkStatus.APPROVED,
                        updatedAt = minsAgo(8),
                        estimatedCost = 5800.0
                    )
                ),
                steps = WorkflowSteps(inv = minsAgo(155), jc = minsAgo(146)),
                updatedAt = minsAgo(8),
                placeChangedAt = minsAgo(120),
                locationHistory = listOf(PlaceMove(WorkshopPlace.G, minsAgo(120))),
                isSample = true
            ),
            ServiceCar(
                id = UUID.randomUUID().toString(),
                visitId = "",
                plate = "MH14GH0987",
                entryDate = today,
                timeIn = minsAgo(140),
                type = JobType.THREE_M,
                customerType = CustomerType.WALK_IN,
                customerName = "Aditi Nair",
                phone = "9850011234",
                jobCardNo = "4518",
                promisedAt = minsFromNow(30),
                model = "Civic",
                colour = "Crystal Black Pearl",
                odometerKm = 41500,
                fuelLevel = FuelLevel.HALF,
                estimatedAmount = 4800.0,
                place = WorkshopPlace.THREE_M,
                note = "Interior cleaning + ceramic polish",
                steps = WorkflowSteps(inv = minsAgo(136), jc = minsAgo(128)),
                updatedAt = minsAgo(126),
                placeChangedAt = minsAgo(90),
                locationHistory = listOf(PlaceMove(WorkshopPlace.THREE_M, minsAgo(90))),
                isSample = true
            ),
            ServiceCar(
                id = UUID.randomUUID().toString(),
                visitId = "",
                plate = "MH12PQ8810",
                entryDate = today,
                timeIn = minsAgo(300),
                type = JobType.BODY,
                customerType = CustomerType.PND,
                customerName = "Neha Kapoor",
                phone = "9822778899",
                driverName = "Suresh",
                driverPhone = "9921456789",
                jobCardNo = "4509",
                promisedAt = minsAgo(90), // late!
                model = "WR-V",
                colour = "Phoenix Orange Pearl",
                odometerKm = 52340,
                fuelLevel = FuelLevel.QUARTER,
                estimatedAmount = 14500.0,
                finalAmount = 14800.0,
                place = WorkshopPlace.READY,
                note = "Came from body shop — rear bumper job",
                steps = WorkflowSteps(
                    inv = minsAgo(295),
                    jc = minsAgo(285),
                    fi = minsAgo(70),
                    close = minsAgo(55)
                ),
                updatedAt = minsAgo(55),
                placeChangedAt = minsAgo(50),
                locationHistory = listOf(
                    PlaceMove(WorkshopPlace.BODYSHOP, minsAgo(260)),
                    PlaceMove(WorkshopPlace.READY, minsAgo(50))
                ),
                isSample = true
            ),
            ServiceCar(
                id = UUID.randomUUID().toString(),
                visitId = "",
                plate = "MH12RS2020",
                entryDate = today,
                timeIn = minsAgo(120),
                type = JobType.PAID,
                customerType = CustomerType.WALK_IN,
                customerName = "Pranav Gokhale",
                phone = "9881098810",
                jobCardNo = "4519",
                promisedAt = minsFromNow(120),
                model = "Jazz",
                colour = "Meteoroid Gray Metallic",
                odometerKm = 63100,
                fuelLevel = FuelLevel.HALF,
                estimatedAmount = 12200.0,
                place = WorkshopPlace.UP,
                additionalWork = listOf(
                    AdditionalWork(
                        id = "s-a4",
                        what = "Clutch plate",
                        status = AdditionalWorkStatus.BOOKED,
                        updatedAt = minsAgo(35),
                        estimatedCost = 9400.0
                    )
                ),
                steps = WorkflowSteps(inv = minsAgo(115), jc = minsAgo(105)),
                updatedAt = minsAgo(35),
                placeChangedAt = minsAgo(95),
                locationHistory = listOf(PlaceMove(WorkshopPlace.UP, minsAgo(95))),
                isSample = true
            ),
            ServiceCar(
                id = UUID.randomUUID().toString(),
                visitId = "",
                plate = "MH12AB1234",
                entryDate = today,
                timeIn = minsAgo(6),
                type = JobType.PAID,
                customerType = CustomerType.WALK_IN,
                customerName = "Rahul Patil",
                phone = "9822123456",
                isCustomerWaiting = true,
                jobCardNo = "",
                promisedAt = minsFromNow(210),
                model = "City",
                colour = "Golden Brown Metallic",
                odometerKm = 29540,
                fuelLevel = FuelLevel.THREE_QUARTER,
                place = WorkshopPlace.G,
                note = "Noise from front left over bumps",
                steps = WorkflowSteps(inv = minsAgo(3)),
                updatedAt = minsAgo(3),
                placeChangedAt = minsAgo(6),
                locationHistory = listOf(PlaceMove(WorkshopPlace.G, minsAgo(6))),
                isSample = true
            ),
            ServiceCar(
                id = UUID.randomUUID().toString(),
                visitId = "",
                plate = "MH12CD4040",
                entryDate = today,
                timeIn = minsAgo(330),
                type = JobType.PAID,
                customerType = CustomerType.PND,
                customerName = "Karan Mehta",
                phone = "9890989098",
                driverName = "Ramesh",
                driverPhone = "9766112233",
                jobCardNo = "4505",
                promisedAt = minsAgo(60),
                model = "Elevate",
                colour = "Modern Steel Metallic",
                odometerKm = 15800,
                fuelLevel = FuelLevel.FULL,
                estimatedAmount = 7200.0,
                finalAmount = 7450.0,
                paymentMode = PaymentMode.UPI,
                place = null,
                steps = WorkflowSteps(
                    inv = minsAgo(325),
                    jc = minsAgo(316),
                    fi = minsAgo(150),
                    close = minsAgo(135),
                    hand = minsAgo(40)
                ),
                updatedAt = minsAgo(40),
                placeChangedAt = minsAgo(40),
                locationHistory = listOf(
                    PlaceMove(WorkshopPlace.G, minsAgo(330)),
                    PlaceMove(WorkshopPlace.FI, minsAgo(150)),
                    PlaceMove(WorkshopPlace.READY, minsAgo(120))
                ),
                isSample = true
            )
        )

        return raw.sortedBy { it.timeIn }.mapIndexed { index, car ->
            car.copy(visitId = "$prefix-${TimeFormatter.pad2(index + 1)}")
        }
    }
}
