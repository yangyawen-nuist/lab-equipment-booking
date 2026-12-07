package cn.nuist.equipment

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class BookingServiceTest {
    @Test
    fun `booking persists and overlapping booking is rejected`(@TempDir directory: Path) {
        val file = directory.resolve("equipment.json")
        val service = BookingService(JsonFileRepository(file))
        val equipment = service.addEquipment("Microscope", "Optics", "A101")
        service.book(equipment.id, "Alex", "2026-12-08T09:00", "2026-12-08T10:00", "Lab exercise")
        assertThrows(ValidationException::class.java) {
            service.book(equipment.id, "Sam", "2026-12-08T09:30", "2026-12-08T11:00", "Overlapping booking")
        }
        assertEquals(1, BookingService(JsonFileRepository(file)).listBookings().size)
    }

    @Test
    fun `cancel updates booking status`(@TempDir directory: Path) {
        val file = directory.resolve("equipment.json")
        val service = BookingService(JsonFileRepository(file))
        val equipment = service.addEquipment("Oscilloscope", "Electronics", "B202")
        val booking = service.book(equipment.id, "Jordan", "2026-12-08T09:00", "2026-12-08T10:00", "Measurement")
        service.cancel(booking.id)
        assertEquals(Booking.Status.CANCELLED, service.listBookings().single().status)
    }
}
