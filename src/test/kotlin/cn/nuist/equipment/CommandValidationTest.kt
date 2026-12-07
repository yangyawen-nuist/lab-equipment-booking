package cn.nuist.equipment

import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class CommandValidationTest {
    @Test
    fun `invalid time is rejected`(@TempDir directory: Path) {
        val service = BookingService(JsonFileRepository(directory.resolve("equipment.json")))
        val equipment = service.addEquipment("Balance", "Measurement", "C303")
        assertThrows(ValidationException::class.java) {
            service.book(equipment.id, "User", "tomorrow", "2026-12-08T10:00", "Test")
        }
    }
}
