package cn.nuist.equipment

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories

interface EquipmentRepository {
    fun load(): AppData
    fun save(data: AppData)
}

class JsonFileRepository(private val file: Path) : EquipmentRepository {
    private val json = ObjectMapper().registerKotlinModule().findAndRegisterModules()

    override fun load(): AppData {
        if (!Files.exists(file)) return AppData()
        return runCatching { json.readValue(Files.readString(file), AppData::class.java) }
            .getOrElse {
                throw IllegalStateException("Could not read the data file. Check ${file.toAbsolutePath()}", it)
            }
    }

    override fun save(data: AppData) {
        file.parent?.createDirectories()
        val temporary = file.resolveSibling("${file.fileName}.tmp")
        Files.writeString(temporary, json.writerWithDefaultPrettyPrinter().writeValueAsString(data))
        Files.move(temporary, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING)
    }
}
