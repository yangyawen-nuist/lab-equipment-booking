package cn.nuist.equipment

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class CommandValidationTest {
    @Test
    fun `parser extracts the command and options`() {
        val options = Arguments.parse(arrayOf("--command", "equipment-add", "--name", "Digital Microscope"))
        assertEquals(mapOf("command" to "equipment-add", "name" to "Digital Microscope"), options)
    }

    @Test
    fun `parser rejects a missing option value`() {
        val error = assertThrows(ValidationException::class.java) {
            Arguments.parse(arrayOf("--command", "--name", "Microscope"))
        }
        assertEquals("Expected an option and a value for --command", error.message)
    }

    @Test
    fun `parser rejects an unprefixed argument`() {
        assertThrows(ValidationException::class.java) {
            Arguments.parse(arrayOf("command", "equipment-list"))
        }
    }

    @Test
    fun `invalid time is rejected`(@TempDir directory: Path) {
        val service = BookingService(JsonFileRepository(directory.resolve("equipment.json")))
        val equipment = service.addEquipment("Balance", "Measurement", "C303")
        assertThrows(ValidationException::class.java) {
            service.book(equipment.id, "User", "tomorrow", "2026-12-08T10:00", "Test")
        }
    }
}
