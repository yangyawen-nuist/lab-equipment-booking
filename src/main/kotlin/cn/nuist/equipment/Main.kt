package cn.nuist.equipment

import java.nio.file.Path

fun main(args: Array<String>) {
    try {
        val options = Arguments.parse(args)
        val service = BookingService(JsonFileRepository(Path.of(options["file"] ?: "data/equipment.json")))
        when (options["command"] ?: throw ValidationException("The --command option is required")) {
            "equipment-add" -> {
                val equipment = service.addEquipment(
                    required(options, "name"),
                    required(options, "category"),
                    required(options, "location")
                )
                println("Equipment added: ${equipment.id}")
            }
            "equipment-list" -> service.listEquipment().forEach(::printEquipment)
            "booking-add" -> {
                val booking = service.book(
                    required(options, "equipment"),
                    required(options, "requester"),
                    required(options, "start"),
                    required(options, "end"),
                    required(options, "purpose")
                )
                println("Booking created: ${booking.id}")
            }
            "booking-list" -> service.listBookings().forEach(::printBooking)
            "booking-cancel" -> {
                val id = required(options, "id")
                service.cancel(id)
                println("Booking cancelled: $id")
            }
            else -> throw ValidationException("Unknown command: ${options["command"]}")
        }
    } catch (error: IllegalArgumentException) {
        System.err.println("Error: ${error.message}")
        kotlin.system.exitProcess(2)
    } catch (error: IllegalStateException) {
        System.err.println("Error: ${error.message}")
        kotlin.system.exitProcess(3)
    }
}

internal object Arguments {
    fun parse(args: Array<String>): Map<String, String> {
        val result = linkedMapOf<String, String>()
        var index = 0
        while (index < args.size) {
            val key = args[index].removePrefix("--")
            if (key == args[index] || index + 1 >= args.size || args[index + 1].startsWith("--")) {
                throw ValidationException("Expected an option and a value for --$key")
            }
            result[key] = args[index + 1]
            index += 2
        }
        return result
    }
}

private fun required(options: Map<String, String>, key: String): String =
    options[key]?.takeIf { it.isNotBlank() } ?: throw ValidationException("Missing option --$key")

private fun printEquipment(item: Equipment) = println("${item.id}\t${item.name}\t${item.category}\t${item.location}")
private fun printBooking(item: Booking) {
    val period = "${item.start} -> ${item.end}"
    println("${item.id}\t${item.equipmentId}\t${item.requester}\t$period\t${item.status}")
}
