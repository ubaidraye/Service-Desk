package com.raye.servicedesk.domain.model

sealed class CarAction(val label: String, val isPrimary: Boolean = false) {
    class ToggleStep(
        val step: WorkflowStep,
        label: String,
        isPrimary: Boolean = false
    ) : CarAction(label, isPrimary)

    class SetAdditionalStatus(
        val additionalId: String,
        val status: AdditionalWorkStatus,
        label: String,
        isPrimary: Boolean = false
    ) : CarAction(label, isPrimary)
}

data class NextActionInfo(
    val section: BoardSection,
    val label: String,
    val actions: List<CarAction>,
    val sinceTimestamp: Long,
    val nextStepKey: WorkflowStep? = null
)

enum class SortOption(val code: String, val label: String) {
    ENTRY_OLDEST("entry", "Entry time, oldest first"),
    ENTRY_NEWEST("entryd", "Entry time, newest first"),
    IDLE("idle", "Longest untouched"),
    RANK("rank", "Next step, process order"),
    PROMISED("prom", "Promised time"),
    PLACE("place", "Place"),
    PLATE("plate", "Car number A–Z")
}

enum class DaysFilter(val code: String, val label: String) {
    ANY("any", "Any day"),
    TODAY("today", "Today"),
    YESTERDAY("yday", "Yesterday"),
    LAST_7("7", "Last 7 days"),
    LAST_30("30", "Last 30 days")
}

enum class TimeBucketFilter(val code: String, val label: String) {
    ANY("any", "Any time"),
    AM("am", "Before 12:00"),
    MID("mid", "12:00–16:00"),
    PM("pm", "After 16:00")
}

enum class WaitFilter(val code: String, val label: String, val thresholdMs: Long) {
    ANY("any", "Any", 0L),
    OVER_1H("1h", "Over 1 hour", 3_600_000L),
    OVER_3H("3h", "Over 3 hours", 10_800_000L),
    OVER_1D("1d", "Over 1 day", 86_400_000L)
}

data class FilterState(
    val sort: SortOption = SortOption.ENTRY_OLDEST,
    val sections: Set<BoardSection> = emptySet(),
    val jobTypes: Set<JobType> = emptySet(),
    val customerTypes: Set<CustomerType> = emptySet(),
    val places: Set<WorkshopPlace> = emptySet(),
    val includeNoPlace: Boolean = false,
    val days: DaysFilter = DaysFilter.ANY,
    val timeBucket: TimeBucketFilter = TimeBucketFilter.ANY,
    val wait: WaitFilter = WaitFilter.ANY,
    val lateOnly: Boolean = false,
    val customerWaitingOnly: Boolean = false,
    val selectedDates: Set<String> = emptySet()
) {
    val activeChipCount: Int
        get() = (if (sort != SortOption.ENTRY_OLDEST) 1 else 0) +
            sections.size +
            jobTypes.size +
            customerTypes.size +
            places.size +
            (if (includeNoPlace) 1 else 0) +
            (if (days != DaysFilter.ANY) 1 else 0) +
            (if (timeBucket != TimeBucketFilter.ANY) 1 else 0) +
            (if (wait != WaitFilter.ANY) 1 else 0) +
            (if (selectedDates.isNotEmpty()) 1 else 0) +
            (if (lateOnly) 1 else 0) +
            (if (customerWaitingOnly) 1 else 0)
}
