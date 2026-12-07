package cn.nuist.equipment

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

data class Equipment(
    val id: String,
    val name: String,
    val category: String,
    val location: String,
    val available: Boolean = true
)

data class Booking(
    val id: String,
    val equipmentId: String,
    val requester: String,
    val start: String,
    val end: String,
    val purpose: String,
    val status: Status = Status.ACTIVE
) {
    enum class Status { ACTIVE, CANCELLED }
}

data class AppData(
    val equipment: MutableList<Equipment> = mutableListOf(),
    val bookings: MutableList<Booking> = mutableListOf()
)

object Ids {
    fun newId(): String = UUID.randomUUID().toString().substringBefore('-')
}

object Dates {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    fun parse(value: String): LocalDateTime = runCatching { LocalDateTime.parse(value, formatter) }
        .getOrElse { throw ValidationException("Use an ISO date and time, such as 2026-12-08T09:00") }
}

class ValidationException(message: String) : IllegalArgumentException(message)
class NotFoundException(message: String) : IllegalArgumentException(message)
