package com.raye.servicedesk

import com.raye.servicedesk.domain.model.AdditionalWork
import com.raye.servicedesk.domain.model.AdditionalWorkStatus
import com.raye.servicedesk.domain.model.BoardSection
import com.raye.servicedesk.domain.model.CustomerType
import com.raye.servicedesk.domain.model.JobType
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.model.WorkflowStep
import com.raye.servicedesk.domain.model.WorkflowSteps
import com.raye.servicedesk.domain.model.WorkshopPlace
import com.raye.servicedesk.domain.usecase.WorkflowEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkflowEngineTest {

    private fun baseCar(
        plate: String = "MH12DE7733",
        type: JobType = JobType.PAID,
        cust: CustomerType = CustomerType.WALK_IN,
        steps: WorkflowSteps = WorkflowSteps(),
        addl: List<AdditionalWork> = emptyList(),
        place: WorkshopPlace? = WorkshopPlace.G,
        promisedAt: Long? = null,
        driverName: String = "",
        driverPhone: String = "",
        isCustomerWaiting: Boolean = false
    ) = ServiceCar(
        id = "c1",
        visitId = "261225-01",
        plate = plate,
        entryDate = "2026-12-25",
        timeIn = 1_000L,
        type = type,
        customerType = cust,
        driverName = driverName,
        driverPhone = driverPhone,
        isCustomerWaiting = isCustomerWaiting,
        promisedAt = promisedAt,
        place = place,
        additionalWork = addl,
        steps = steps,
        updatedAt = 1_000L,
        placeChangedAt = 1_000L
    )

    @Test
    fun plateValidationAndFormatting() {
        assertTrue(WorkflowEngine.isValidPlate("mh12de7733"))
        assertTrue(WorkflowEngine.isValidPlate("22BH4521AA"))
        assertFalse(WorkflowEngine.isValidPlate("INVALID"))
        assertEquals("MH 12 DE 7733", WorkflowEngine.formatPlate("mh12-de 7733"))
        assertEquals("22 BH 4521 AA", WorkflowEngine.formatPlate("22bh4521aa"))
    }

    @Test
    fun smartKeyboardPattern() {
        assertFalse(WorkflowEngine.shouldUseNumericKeyboard(""))
        assertFalse(WorkflowEngine.shouldUseNumericKeyboard("M"))
        assertTrue(WorkflowEngine.shouldUseNumericKeyboard("MH"))
        assertTrue(WorkflowEngine.shouldUseNumericKeyboard("MH1"))
        assertFalse(WorkflowEngine.shouldUseNumericKeyboard("MH12"))
        assertTrue(WorkflowEngine.shouldUseNumericKeyboard("MH12AB"))
        assertTrue(WorkflowEngine.shouldUseNumericKeyboard("22"))
    }

    @Test
    fun nextActionFollowsExactWorkshopPriority() {
        // Needs inventory first
        assertEquals(BoardSection.NEEDS_ME, WorkflowEngine.nextAction(baseCar()).section)
        assertEquals(WorkflowStep.INV, WorkflowEngine.nextAction(baseCar()).nextStepKey)

        // Needs job card next
        val afterInv = baseCar(steps = WorkflowSteps(inv = 2_000L))
        assertEquals(WorkflowStep.JC, WorkflowEngine.nextAction(afterInv).nextStepKey)

        // Additional work FOUND overrides workshop
        val found = baseCar(
            steps = WorkflowSteps(inv = 2_000L, jc = 3_000L),
            addl = listOf(AdditionalWork("a1", "Brake pads", AdditionalWorkStatus.FOUND, 4_000L))
        )
        assertEquals(BoardSection.NEEDS_ME, WorkflowEngine.nextAction(found).section)
        assertTrue(WorkflowEngine.nextAction(found).label.contains("Call customer"))

        // Additional work ASKED moves to Waiting
        val asked = baseCar(
            steps = WorkflowSteps(inv = 2_000L, jc = 3_000L),
            addl = listOf(AdditionalWork("a1", "Wipers", AdditionalWorkStatus.ASKED, 4_000L))
        )
        assertEquals(BoardSection.WAITING, WorkflowEngine.nextAction(asked).section)

        // Additional work BOOKED moves to Waiting (Parts manager)
        val booked = baseCar(
            steps = WorkflowSteps(inv = 2_000L, jc = 3_000L),
            addl = listOf(AdditionalWork("a1", "Clutch plate", AdditionalWorkStatus.BOOKED, 4_000L))
        )
        assertEquals(BoardSection.WAITING, WorkflowEngine.nextAction(booked).section)
        assertTrue(WorkflowEngine.nextAction(booked).label.contains("Parts manager"))

        // Normal in workshop
        val inWs = baseCar(steps = WorkflowSteps(inv = 2_000L, jc = 3_000L))
        assertEquals(BoardSection.WORKSHOP, WorkflowEngine.nextAction(inWs).section)

        // After FI -> Close invoice
        val afterFi = baseCar(steps = WorkflowSteps(inv = 2_000L, jc = 3_000L, fi = 5_000L))
        assertEquals(BoardSection.NEEDS_ME, WorkflowEngine.nextAction(afterFi).section)
        assertEquals(WorkflowStep.CLOSE, WorkflowEngine.nextAction(afterFi).nextStepKey)

        // After close -> Pickup (Waiting)
        val ready = baseCar(
            cust = CustomerType.PND,
            steps = WorkflowSteps(inv = 2_000L, jc = 3_000L, fi = 5_000L, close = 6_000L)
        )
        assertEquals(BoardSection.WAITING, WorkflowEngine.nextAction(ready).section)
        assertEquals("Driver pickup", WorkflowEngine.nextAction(ready).label)

        // Handed over -> Done
        val done = baseCar(steps = WorkflowSteps(inv = 2_000L, jc = 3_000L, fi = 5_000L, close = 6_000L, hand = 7_000L))
        assertEquals(BoardSection.DONE, WorkflowEngine.nextAction(done).section)
    }

    @Test
    fun movingPastFiAutoTicksFiForPaidButOnlyReadyFor3M() {
        val paid = baseCar(type = JobType.PAID, steps = WorkflowSteps(inv = 100L, jc = 200L))
        val (paidMoved, paidMsg) = WorkflowEngine.movePlace(paid, WorkshopPlace.AUTO, nowMillis = 500L)
        assertEquals(500L, paidMoved.steps.fi)
        assertTrue(paidMsg.contains("FI done"))

        val threeM = baseCar(type = JobType.THREE_M, steps = WorkflowSteps(inv = 100L, jc = 200L))
        val (threeMMid, _) = WorkflowEngine.movePlace(threeM, WorkshopPlace.DRY, nowMillis = 500L)
        assertNull(threeMMid.steps.fi)
        val (threeMReady, threeMMsg) = WorkflowEngine.movePlace(threeMMid, WorkshopPlace.READY, nowMillis = 600L)
        assertEquals(600L, threeMReady.steps.fi)
        assertTrue(threeMMsg.contains("3M work done"))
    }

    @Test
    fun handoverClearsPlaceAndUntickClearsAccounts() {
        val car = baseCar(steps = WorkflowSteps(inv = 100L, jc = 200L, fi = 300L, close = 400L))
        val (handed, _) = WorkflowEngine.toggleStep(car, WorkflowStep.HAND, nowMillis = 500L)
        assertNull(handed.place)
        assertNotNull(handed.steps.hand)

        val (withAcc, _) = WorkflowEngine.toggleStep(handed, WorkflowStep.ACC, nowMillis = 600L)
        assertNotNull(withAcc.steps.acc)

        val (reopened, _) = WorkflowEngine.toggleStep(withAcc, WorkflowStep.HAND, nowMillis = 700L)
        assertNull(reopened.steps.hand)
        assertNull(reopened.steps.acc)
    }

    @Test
    fun lateDetection() {
        val car = baseCar(promisedAt = 10_000L)
        assertTrue(WorkflowEngine.isLate(car, nowMillis = 12_000L))
        assertFalse(WorkflowEngine.isLate(car, nowMillis = 8_000L))
        val delivered = car.copy(steps = WorkflowSteps(hand = 9_000L))
        assertFalse(WorkflowEngine.isLate(delivered, nowMillis = 12_000L))
    }

    @Test
    fun customerWaitingLogicAndDriverSummary() {
        val waitingOpen = baseCar(
            cust = CustomerType.WALK_IN,
            isCustomerWaiting = true,
            steps = WorkflowSteps(inv = 2_000L, jc = 3_000L),
            addl = listOf(AdditionalWork("a1", "Brake pads", AdditionalWorkStatus.FOUND, 4_000L))
        )
        assertTrue(WorkflowEngine.isCustomerWaitingActive(waitingOpen))
        assertTrue(WorkflowEngine.nextAction(waitingOpen).label.startsWith("Speak to customer:"))

        val waitingReady = waitingOpen.copy(
            additionalWork = emptyList(),
            steps = WorkflowSteps(inv = 2_000L, jc = 3_000L, fi = 5_000L, close = 6_000L)
        )
        assertEquals("Waiting customer pickup", WorkflowEngine.nextAction(waitingReady).label)

        val waitingDelivered = waitingReady.copy(steps = waitingReady.steps.copy(hand = 7_000L))
        assertFalse(WorkflowEngine.isCustomerWaitingActive(waitingDelivered))

        val pndWithFlag = baseCar(
            cust = CustomerType.PND,
            isCustomerWaiting = true,
            driverName = "Mahesh",
            driverPhone = "9890123456"
        )
        assertFalse(WorkflowEngine.isCustomerWaitingActive(pndWithFlag))
        assertEquals("Mahesh · 9890123456", WorkflowEngine.driverSummary(pndWithFlag))
        assertEquals("Mahesh", WorkflowEngine.driverSummary(pndWithFlag.copy(driverPhone = "")))
        assertEquals("", WorkflowEngine.driverSummary(baseCar(cust = CustomerType.PND)))
    }
}
