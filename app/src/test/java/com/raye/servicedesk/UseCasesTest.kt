package com.raye.servicedesk

import com.raye.servicedesk.data.seed.SampleCarsProvider
import com.raye.servicedesk.domain.model.FilterState
import com.raye.servicedesk.domain.model.JobType
import com.raye.servicedesk.domain.model.SortOption
import com.raye.servicedesk.domain.usecase.ComputeWorkshopStatsUseCase
import com.raye.servicedesk.domain.usecase.CsvImportExportUseCase
import com.raye.servicedesk.domain.usecase.FilterAndSortCarsUseCase
import com.raye.servicedesk.domain.usecase.FormatCustomerMessageUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UseCasesTest {

    private val filterUseCase = FilterAndSortCarsUseCase()
    private val statsUseCase = ComputeWorkshopStatsUseCase()
    private val csvUseCase = CsvImportExportUseCase()
    private val messageUseCase = FormatCustomerMessageUseCase()

    @Test
    fun csvRoundTripExportAndImport() {
        val samples = SampleCarsProvider.buildSamples()
        val csv = csvUseCase.exportToCsv(samples)
        val result = csvUseCase.importFromCsv(csv, existingCars = emptyList(), onlyOpen = true)
        assertNull(result.error)
        assertTrue(result.added >= 7)
        assertEquals(1, result.skipped) // 1 sample car is already delivered
    }

    @Test
    fun csvRejectsInvalidHeader() {
        val res = csvUseCase.importFromCsv("foo,bar\n1,2", emptyList(), onlyOpen = true)
        assertTrue(res.error != null)
    }

    @Test
    fun filterAndSortMatchesPlateNameAndJobType() {
        val now = System.currentTimeMillis()
        val samples = SampleCarsProvider.buildSamples(now)

        val couponOnly = filterUseCase(samples, FilterState(jobTypes = setOf(JobType.COUPON)), "", now)
        assertEquals(2, couponOnly.size)

        val byName = filterUseCase(samples, FilterState(), "Sneha", now)
        assertEquals(1, byName.size)
        assertEquals("MH12KT4521", byName.first().plate)

        val byPlateSorted = filterUseCase(samples, FilterState(sort = SortOption.PLATE), "", now)
        assertEquals(byPlateSorted.map { it.plate }.sorted(), byPlateSorted.map { it.plate })

        val lateOnly = filterUseCase(samples, FilterState(lateOnly = true), "", now)
        assertEquals(2, lateOnly.size)
    }

    @Test
    fun workshopStatsAreConsistent() {
        val now = System.currentTimeMillis()
        val samples = SampleCarsProvider.buildSamples(now)
        val stats = statsUseCase(samples, now)

        assertEquals(9, stats.totalCars)
        assertEquals(8, stats.openCount)
        assertEquals(1, stats.deliveredTodayCount)
        assertEquals(2, stats.lateCount)
        assertEquals(1, stats.pendingAccountsCopies)
        assertTrue(stats.totalBilledToday > 0.0)
        assertTrue(stats.placeOccupancy.isNotEmpty())
    }

    @Test
    fun customerMessageIncludesPlateAndContext() {
        val samples = SampleCarsProvider.buildSamples()
        val carWithFoundWork = samples.first { it.plate == "22BH4521AA" }
        val msg = messageUseCase(carWithFoundWork)
        assertTrue(msg.contains("22 BH 4521 AA"))
        assertTrue(msg.contains("Front brake pads"))

        val readyCar = samples.first { it.plate == "MH12PQ8810" }
        val readyMsg = messageUseCase(readyCar)
        assertTrue(readyMsg.contains("ready for pickup"))
    }
}
