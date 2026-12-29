package com.raye.servicedesk.domain.usecase

import com.raye.servicedesk.domain.model.CsvImportResult
import com.raye.servicedesk.domain.model.CustomerType
import com.raye.servicedesk.domain.model.JobType
import com.raye.servicedesk.domain.model.PlaceMove
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.model.WorkflowSteps
import com.raye.servicedesk.domain.model.WorkshopPlace
import com.raye.servicedesk.domain.util.TimeFormatter
import java.util.Calendar
import java.util.UUID

class CsvImportExportUseCase {
    private val months = listOf("jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec")

    fun parseCsvRows(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < text.length && text[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    field.append(ch)
                }
            } else {
                when (ch) {
                    '"' -> inQuotes = true
                    ',' -> {
                        currentRow.add(field.toString())
                        field.clear()
                    }
                    '\n', '\r' -> {
                        if (ch == '\r' && i + 1 < text.length && text[i + 1] == '\n') i++
                        currentRow.add(field.toString())
                        rows.add(currentRow.toList())
                        currentRow.clear()
                        field.clear()
                    }
                    else -> field.append(ch)
                }
            }
            i++
        }
        if (field.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(field.toString())
            rows.add(currentRow.toList())
        }
        return rows.filter { row -> row.any { it.isNotBlank() } }
    }

    fun parseTimestamp(raw: String, dateKey: String): Long? {
        val v = raw.trim()
        if (v.isEmpty()) return null
        val calBase = TimeFormatter.parseDateKey(dateKey) ?: return null
        val year = calBase.get(Calendar.YEAR)
        val baseMonth = calBase.get(Calendar.MONTH)

        val dateTimeMatch = Regex("^(\\d{1,2})\\s+([A-Za-z]{3})\\w*\\s+(\\d{1,2}):(\\d{2})$").matchEntire(v)
        if (dateTimeMatch != null) {
            val mo = months.indexOf(dateTimeMatch.groupValues[2].lowercase())
            if (mo < 0) return null
            val yr = if (mo < baseMonth) year + 1 else year
            return Calendar.getInstance().apply {
                set(
                    yr, mo, dateTimeMatch.groupValues[1].toInt(),
                    dateTimeMatch.groupValues[3].toInt(), dateTimeMatch.groupValues[4].toInt(), 0
                )
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        val timeMatch = Regex("^(\\d{1,2}):(\\d{2})$").matchEntire(v)
        if (timeMatch != null) {
            return calBase.apply {
                set(Calendar.HOUR_OF_DAY, timeMatch.groupValues[1].toInt())
                set(Calendar.MINUTE, timeMatch.groupValues[2].toInt())
            }.timeInMillis
        }

        val isoMatch = Regex("^(\\d{4}-\\d{2}-\\d{2})[T ](\\d{1,2}):(\\d{2})$").matchEntire(v)
        if (isoMatch != null) {
            val cal = TimeFormatter.parseDateKey(isoMatch.groupValues[1]) ?: return null
            return cal.apply {
                set(Calendar.HOUR_OF_DAY, isoMatch.groupValues[2].toInt())
                set(Calendar.MINUTE, isoMatch.groupValues[3].toInt())
            }.timeInMillis
        }

        return null
    }

    fun importFromCsv(
        csvText: String,
        existingCars: List<ServiceCar>,
        onlyOpen: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): CsvImportResult {
        val rows = parseCsvRows(csvText)
        if (rows.size < 2) {
            return CsvImportResult(existingCars, 0, 0, 0, 0, 0, error = "No rows found.")
        }

        val headers = rows.first().map { it.trim().lowercase() }
        fun col(vararg names: String): Int {
            for (name in names) {
                val idx = headers.indexOf(name)
                if (idx >= 0) return idx
            }
            return -1
        }

        val plateCol = col("car number")
        val dateCol = col("date")
        if (plateCol < 0 || dateCol < 0) {
            return CsvImportResult(
                existingCars, 0, 0, 0, 0, 0,
                error = "This doesn’t look like a Service Desk CSV (no “Car number” / “Date” column)."
            )
        }

        val vidCol = col("visit id")
        val modelCol = col("model")
        val colourCol = col("colour", "color")
        val nameCol = col("customer name", "customer", "driver")
        val phoneCol = col("phone")
        val driverNameCol = col("driver name")
        val driverPhoneCol = col("driver phone", "driver number")
        val customerWaitingCol = col("customer waiting")
        val jcNoCol = col("job card no", "job card number")
        val svcCol = col("service", "job type")
        val tinCol = col("time in", "gate in")
        val promCol = col("promised")
        val statusCol = col("status")
        val invCol = col("inventory done")
        val jcCol = col("job card done", "job control done")
        val estCol = col("estimate explained done", "estimation done")
        val quoCol = col("quotation done")
        val bayCol = col("ws bay done", "job control done")
        val fiCol = col("final inspection done")
        val washCol = col("washing done")
        val roadCol = col("road test done")
        val readyCol = col("car ready done")
        val infCol = col("customer informed done")
        val explCol = col("work & cost explained done")
        val delCol = col("delivered done", "delivery done")
        val placeCol = col("current place")
        val movesCol = col("place moves")
        val estAmtCol = col("estimated inr", "estimate inr", "estimate", "estimated amount")
        val finalAmtCol = col("final inr", "final bill", "final amount", "bill inr")
        val payModeCol = col("payment mode", "payment")
        val noteCol = col("note")

        val working = existingCars.toMutableList()
        var added = 0
        var updated = 0
        var removedDelivered = 0
        var duplicates = 0
        var skipped = 0

        rows.drop(1).forEach { row ->
            fun cell(idx: Int): String = if (idx in row.indices) row[idx].trim() else ""
            val plate = WorkflowEngine.normalizePlate(cell(plateCol))
            val date = cell(dateCol)
            if (plate.isEmpty() || !Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(date)) {
                skipped++
                return@forEach
            }

            fun t(idx: Int) = parseTimestamp(cell(idx), date)
            val status = cell(statusCol).lowercase()
            val deliveredAt = t(delCol) ?: if (status == "delivered") {
                t(explCol) ?: t(readyCol) ?: t(invCol) ?: nowMillis
            } else null

            val existingIdx = working.indexOfFirst { it.plate == plate && it.entryDate == date }
            if (existingIdx >= 0 && !working[existingIdx].isImported) {
                duplicates++
                return@forEach
            }
            val wasUpdate = existingIdx >= 0
            if (wasUpdate) working.removeAt(existingIdx)

            if (onlyOpen && deliveredAt != null) {
                if (wasUpdate) removedDelivered++ else skipped++
                return@forEach
            }

            val dayStart = TimeFormatter.parseDateKey(date)?.timeInMillis ?: nowMillis
            val timeIn = t(tinCol) ?: t(invCol) ?: (dayStart + 9 * 3_600_000L)

            var inv = t(invCol)
            var jc = t(jcCol) ?: t(estCol) ?: t(quoCol) ?: t(bayCol)
            var fi = t(fiCol) ?: t(roadCol) ?: t(washCol) ?: t(readyCol)
            var close = t(explCol) ?: t(infCol) ?: t(readyCol)
            var hand: Long? = null
            var acc: Long? = null

            if (status == "ready") {
                fi = fi ?: timeIn
                close = close ?: fi
            }
            if (deliveredAt != null) {
                inv = inv ?: timeIn
                jc = jc ?: timeIn
                fi = fi ?: deliveredAt
                close = close ?: deliveredAt
                hand = deliveredAt
                acc = deliveredAt
            }

            var prev = timeIn
            val moves = cell(movesCol)
                .split(">")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .mapNotNull { segment ->
                    val m = Regex("^(.*\\S)\\s+(\\d{1,2}):(\\d{2})$").matchEntire(segment) ?: return@mapNotNull null
                    var ts = dayStart + (m.groupValues[2].toLong() * 60 + m.groupValues[3].toLong()) * 60_000L
                    while (ts < prev - 60_000L) ts += 86_400_000L
                    prev = ts
                    val place = WorkshopPlace.fromCode(m.groupValues[1]) ?: return@mapNotNull null
                    PlaceMove(place, ts)
                }

            val place = if (deliveredAt != null) null else {
                WorkshopPlace.fromCode(cell(placeCol)) ?: moves.lastOrNull()?.place ?: WorkshopPlace.G
            }
            if (deliveredAt == null && place != null && place.isAfterFi && fi == null) {
                fi = moves.lastOrNull()?.timestamp ?: timeIn
            }

            val svc = cell(svcCol).lowercase()
            val note = cell(noteCol)
            val noteLower = note.lowercase()
            val driverName = cell(driverNameCol)
            val driverPhone = cell(driverPhoneCol)
            val jobType = when {
                Regex("body").containsMatchIn("$svc $noteLower") -> JobType.BODY
                Regex("only\\s*3m").containsMatchIn(noteLower) || svc.startsWith("3m") -> JobType.THREE_M
                Regex("free|coupon").containsMatchIn("$svc $noteLower") -> JobType.COUPON
                else -> JobType.PAID
            }
            val customerType = if (
                driverName.isNotBlank() ||
                driverPhone.isNotBlank() ||
                Regex("pick\\s*up|drop|pnd").containsMatchIn(noteLower)
            ) {
                CustomerType.PND
            } else CustomerType.WALK_IN

            val estAmt = cell(estAmtCol).filter { it.isDigit() || it == '.' }.toDoubleOrNull()
            val finalAmt = cell(finalAmtCol).filter { it.isDigit() || it == '.' }.toDoubleOrNull()
            val payStr = cell(payModeCol).lowercase()
            val payMode = com.raye.servicedesk.domain.model.PaymentMode.entries.firstOrNull {
                it.label.lowercase() == payStr || it.code == payStr
            } ?: com.raye.servicedesk.domain.model.PaymentMode.NONE

            val lastTs = listOfNotNull(timeIn, inv, jc, fi, close, hand, acc)
                .plus(moves.map { it.timestamp })
                .maxOrNull() ?: timeIn

            val visitId = cell(vidCol).ifEmpty {
                "${TimeFormatter.visitIdDatePrefix(date)}-${TimeFormatter.pad2(added + 1)}"
            }

            val customerWaitingRaw = cell(customerWaitingCol).lowercase()
            val isCustomerWaiting = customerType == CustomerType.WALK_IN &&
                customerWaitingRaw in setOf("yes", "true", "1", "waiting")

            working.add(
                ServiceCar(
                    id = UUID.randomUUID().toString(),
                    visitId = visitId,
                    plate = plate,
                    entryDate = date,
                    timeIn = timeIn,
                    type = jobType,
                    customerType = customerType,
                    customerName = cell(nameCol),
                    phone = cell(phoneCol),
                    driverName = driverName,
                    driverPhone = driverPhone,
                    isCustomerWaiting = isCustomerWaiting,
                    jobCardNo = cell(jcNoCol),
                    promisedAt = t(promCol),
                    model = cell(modelCol),
                    colour = cell(colourCol),
                    estimatedAmount = estAmt,
                    finalAmount = finalAmt,
                    paymentMode = payMode,
                    place = place,
                    note = note,
                    steps = WorkflowSteps(inv, jc, fi, close, hand, acc),
                    updatedAt = lastTs,
                    placeChangedAt = moves.lastOrNull()?.timestamp ?: timeIn,
                    locationHistory = moves,
                    isImported = true
                )
            )
            if (wasUpdate) updated++ else added++
        }

        return CsvImportResult(working, added, updated, removedDelivered, duplicates, skipped)
    }

    fun exportToCsv(cars: List<ServiceCar>): String {
        fun esc(v: String): String =
            if (v.contains(',') || v.contains('"') || v.contains('\n')) {
                "\"${v.replace("\"", "\"\"")}\""
            } else v

        fun fmtTs(ts: Long?): String = ts?.let { TimeFormatter.dateTimeShort(it) } ?: ""

        val header = listOf(
            "Visit ID", "Date", "Car number", "Model", "Colour", "Service", "Customer", "Phone",
            "Driver name", "Driver phone", "Customer waiting",
            "Job card no", "Time in", "Promised", "Status", "Current place",
            "Inventory done", "Job card done", "Final inspection done", "Delivered done",
            "Place moves", "Estimated INR", "Final INR", "Payment mode", "Note"
        ).joinToString(",")

        val lines = cars.sortedBy { it.timeIn }.map { car ->
            val status = when {
                car.isDelivered -> "Delivered"
                car.steps.close != null -> "Ready"
                else -> "Open"
            }
            val moves = car.locationHistory.joinToString(" > ") {
                "${it.place.label} ${TimeFormatter.timeHm(it.timestamp)}"
            }
            listOf(
                car.visitId,
                car.entryDate,
                WorkflowEngine.formatPlate(car.plate),
                car.model,
                car.colour,
                car.type.label,
                car.customerName.ifEmpty { car.customerType.label },
                car.phone,
                car.driverName,
                car.driverPhone,
                if (car.isCustomerWaiting) "Yes" else "",
                car.jobCardNo,
                fmtTs(car.timeIn),
                fmtTs(car.promisedAt),
                status,
                car.place?.label ?: "",
                fmtTs(car.steps.inv),
                fmtTs(car.steps.jc),
                fmtTs(car.steps.fi),
                fmtTs(car.steps.hand),
                moves,
                car.estimatedAmount?.toInt()?.toString() ?: "",
                car.finalAmount?.toInt()?.toString() ?: "",
                if (car.paymentMode.code == "none") "" else car.paymentMode.label,
                car.note
            ).joinToString(",") { esc(it) }
        }

        return (listOf(header) + lines).joinToString("\n")
    }
}
