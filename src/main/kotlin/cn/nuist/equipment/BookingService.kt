package cn.nuist.equipment

class BookingService(private val repository: EquipmentRepository) {
    private val data = repository.load()
    private val equipmentById = data.equipment.associateByTo(linkedMapOf(), Equipment::id)

    fun addEquipment(name: String, category: String, location: String): Equipment {
        requireText(name, "Equipment name")
        requireText(category, "Equipment category")
        requireText(location, "Location")
        val equipment = Equipment(Ids.newId(), name.trim(), category.trim(), location.trim())
        data.equipment += equipment
        persist()
        equipmentById.putIfAbsent(equipment.id, equipment)
        return equipment
    }

    fun listEquipment(): List<Equipment> = data.equipment.toList()

    fun book(equipmentId: String, requester: String, startText: String, endText: String, purpose: String): Booking {
        requireText(requester, "Requester")
        requireText(purpose, "Purpose")
        val equipment = findEquipment(equipmentId)
        val start = Dates.parse(startText)
        val end = Dates.parse(endText)
        if (!end.isAfter(start)) throw ValidationException("The end time must be after the start time")
        val overlap = data.bookings.any { existing ->
            existing.equipmentId == equipment.id && existing.status == Booking.Status.ACTIVE &&
                start < Dates.parse(existing.end) && end > Dates.parse(existing.start)
        }
        if (overlap) throw ValidationException("This equipment already has a booking during that time")
        val booking = Booking(Ids.newId(), equipment.id, requester.trim(), startText, endText, purpose.trim())
        data.bookings += booking
        persist()
        return booking
    }

    fun listBookings(): List<Booking> = data.bookings.toList()

    fun cancel(bookingId: String) {
        val index = data.bookings.indexOfFirst { it.id == bookingId }
        if (index < 0) throw NotFoundException("Booking not found: $bookingId")
        data.bookings[index] = data.bookings[index].copy(status = Booking.Status.CANCELLED)
        persist()
    }

    private fun findEquipment(id: String): Equipment =
        equipmentById[id] ?: throw NotFoundException("Equipment not found: $id")

    private fun persist() = repository.save(data)

    private fun requireText(value: String, label: String) {
        if (value.isBlank()) throw ValidationException("$label must not be blank")
    }
}
