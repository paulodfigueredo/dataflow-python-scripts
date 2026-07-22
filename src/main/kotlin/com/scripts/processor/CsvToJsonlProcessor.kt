package com.scripts.processor

import com.google.gson.Gson
import com.scripts.SchemaColumn
import com.scripts.util.JsonlWriter
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import java.io.StringReader
import java.math.BigDecimal
import java.math.RoundingMode
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.io.path.extension
import kotlin.io.path.isRegularFile
import kotlin.io.path.name

class CsvToJsonlProcessor(
    private val schemaDefinition: List<SchemaColumn>
) {
    private val gson = Gson()
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun processSingleFile(inputPath: Path, outputPath: Path): Int {
        val resolvedOutput = resolveOutputPath(outputPath)

        println("Iniciando leitura: $inputPath")
        println("Arquivo de saída: $resolvedOutput")

        var linesProcessed = 0

        Files.newBufferedReader(inputPath, StandardCharsets.UTF_8).use { reader ->
            Files.newBufferedWriter(resolvedOutput, StandardCharsets.UTF_8).use { writer ->
                reader.lineSequence().forEach { line ->
                    if (processLine(line, writer)) {
                        linesProcessed++
                    }
                }
            }
        }

        println("Processamento concluído! $linesProcessed linhas salvas.")
        return linesProcessed
    }

    fun processDirectory(inputDir: Path, outputPath: Path): ProcessingSummary {
        val resolvedOutput = resolveOutputPath(outputPath)

        println("Iniciando leitura da pasta: $inputDir")
        println("Arquivo de saída consolidado: $resolvedOutput")

        var linesProcessed = 0
        var filesProcessed = 0

        Files.newBufferedWriter(resolvedOutput, StandardCharsets.UTF_8).use { writer ->
            Files.list(inputDir).use { stream ->
                stream
                    .filter { it.isRegularFile() && it.extension.equals("csv", ignoreCase = true) }
                    .sorted()
                    .forEach { csvFile ->
                        println("Processando: ${csvFile.name}...")
                        filesProcessed++

                        Files.newBufferedReader(csvFile, StandardCharsets.UTF_8).use { reader ->
                            reader.lineSequence().forEach { line ->
                                if (processLine(line, writer)) {
                                    linesProcessed++
                                }
                            }
                        }
                    }
            }
        }

        println()
        println("Processamento concluído!")
        println("Total de arquivos lidos: $filesProcessed")
        println("Total de linhas salvas: $linesProcessed")

        return ProcessingSummary(filesProcessed, linesProcessed)
    }

    private fun processLine(line: String, writer: java.io.BufferedWriter): Boolean {
        if (line.isBlank()) {
            return false
        }

        val records = CSVParser.parse(StringReader(line), CSVFormat.DEFAULT).records
        if (records.isEmpty()) return false

        return try {
            val record = records[0]
            if (schemaDefinition.isNotEmpty() &&
                record.get(0).equals(schemaDefinition[0].name, ignoreCase = true)) {
                return false
            }

            val jsonMap = mutableMapOf<String, Any?>()

            for (col in schemaDefinition) {
                val rawValue = if (col.indice < record.size()) record.get(col.indice) else ""
                if(rawValue == "Esporte E Recreação,ATIVI ARTISTA PLASTICO"){
                    print(true)
                }
                if (rawValue.isNotBlank()) {
                    jsonMap[col.name] = processValue(rawValue, col.type)
                } else {
                    jsonMap[col.name] = null // Garante valores nulos em campos vazios (NULLABLE)
                }
            }

            writer.write(gson.toJson(jsonMap))
            writer.newLine()
            true
        } catch (exception: Exception) {
            println("Erro ao processar a linha: '${line.trim()}'. Erro: $exception")
            false
        }
    }

    private fun processValue(value: String, type: String): Any {
        // Remove espaços no início e no fim e aspas duplas residuais
        val cleanValue = value.trim().removeSurrounding("\"")

        return when (type.uppercase()) {
            "STRING" -> {
                // Aplica lowercase e substitui múltiplos espaços seguidos por um só
                cleanValue.lowercase().replace("\\s+".toRegex(), " ")
            }
            "DATE" -> {
                // Converte de yyyy-MM-dd para Timestamp Unix (Milis)
                try {
                    val localDate = LocalDate.parse(cleanValue, dateFormatter)
                    localDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                }catch (e: Exception){
                    print(e)
                }
            }
            "FLOAT" -> {
                // Normaliza padrão brasileiro/americano de decimais e aplica RoundingMode
                val normalized = cleanValue.replace(",", ".")
                BigDecimal(normalized).setScale(2, RoundingMode.HALF_UP).toDouble()
            }
            "INTEGER" -> {
                cleanValue.toLong()
            }
            else -> cleanValue
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false

        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
        }
        result.add(current.toString())
        return result
    }

    private fun resolveOutputPath(outputPath: Path): Path {
        return if (outputPath.extension.equals("jsonl", ignoreCase = true)) {
            outputPath
        } else {
            outputPath.resolveSibling("${outputPath.fileName}.jsonl")
        }
    }
}

data class ProcessingSummary(
    val filesProcessed: Int,
    val linesProcessed: Int,
)
