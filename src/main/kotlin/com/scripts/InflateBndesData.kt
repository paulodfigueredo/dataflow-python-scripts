import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import java.io.BufferedWriter
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Random

fun main() {
    val inputFile = File("bndes_original.csv") // Seu CSV original de ~20MB
    val outputDir = File("./dataset_inflado_bndes").apply { mkdirs() }

    val targetSizeBytes = 1_073_741_824L // 1 GB em bytes
    val totalFilesNeeded = 100 // Total de arquivos de 1 GB (100 GB)

    println("--- INICIANDO INFLAÇÃO DE DADOS BNDES COM APACHE COMMONS CSV ---")

    if (!inputFile.exists()) {
        println("ERRO: Arquivo '${inputFile.name}' não encontrado no diretório atual.")
        return
    }

    // 1. Ler o arquivo CSV original tratando quebras de linha embutidas com Commons CSV
    val fileReader = FileReader(inputFile)
    val parser = CSVParser.parse(fileReader, CSVFormat.DEFAULT.withFirstRecordAsHeader())

    val headers = parser.headerMap.keys.toList()
    val headerMap = parser.headerMap // Mapeamento da coluna para seu índice (0..44)

    // Carregar todas as linhas e SANITIZAR quebras de linha internas (\n e \r)
    val rawRows: List<List<String>> = parser.records.map { record ->
        record.map { field ->
            field.replace("\r\n", " ")
                .replace("\n", " ")
                .replace("\r", " ")
                .replace("\\s+".toRegex(), " ") // Remove múltiplos espaços duplicados
                .trim()
        }
    }
    fileReader.close()

    val headerLine = headers.joinToString(",") { formatField(it) }

    println("Base original carregada e sanitizada! Total de registros base: ${rawRows.size}")

    var totalRowsWritten = 0L
    val random = Random()
    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    // 2. Gerar cada um dos 100 arquivos de 1 GB
    for (fileCount in 1..totalFilesNeeded) {
        val fileName = String.format("bndes_dataset_%03d.csv", fileCount)
        val outputFile = File(outputDir, fileName)
        println("[$fileCount/$totalFilesNeeded] Gerando arquivo: ${outputFile.path}...")

        var iteration = 0
        val writer = BufferedWriter(FileWriter(outputFile))

        // Escrever o cabeçalho no novo arquivo
        writer.write(headerLine)
        writer.newLine()

        // Preencher o arquivo até que ele atinja o tamanho alvo (1 GB)
        while (outputFile.length() < targetSizeBytes) {
            iteration++

            for (row in rawRows) {
                val fields = row.toMutableList()

                // --- MUTAÇÕES ANTI-CACHE E ANTI-REDUNDÂNCIA ---

                // A) STRING (id_contrato e cnpj_cliente)
                headerMap["id_contrato"]?.let { idx ->
                    if (idx < fields.size && fields[idx].isNotEmpty()) {
                        fields[idx] = "${fields[idx]}_f${fileCount}_i${iteration}"
                    }
                }

                headerMap["cnpj_cliente"]?.let { idx ->
                    if (idx < fields.size && fields[idx].length == 14) {
                        val baseCnpj = fields[idx].substring(0, 10)
                        val sufixo = (iteration % 9000) + 1000
                        fields[idx] = "$baseCnpj$sufixo"
                    }
                }

                // B) DATE (data_contratacao)
                headerMap["data_contratacao"]?.let { idx ->
                    if (idx < fields.size && fields[idx].isNotEmpty()) {
                        try {
                            val dt = LocalDate.parse(fields[idx], dateFormatter)
                            val dtModified = dt.plusDays((iteration % 365).toLong())
                            fields[idx] = dtModified.format(dateFormatter)
                        } catch (e: DateTimeParseException) {
                            // Mantém o original se falhar o parse
                        }
                    }
                }

                // C) FLOAT (valor_contratado, valor_desembolsado, taxa_juros)
                headerMap["valor_contratado"]?.let { idx ->
                    if (idx < fields.size && fields[idx].isNotEmpty()) {
                        fields[idx].toDoubleOrNull()?.let { valDouble ->
                            fields[idx] = String.format("%.2f", valDouble + (iteration * 10.50))
                                .replace(",", ".")
                        }
                    }
                }

                headerMap["valor_desembolsado"]?.let { idx ->
                    if (idx < fields.size && fields[idx].isNotEmpty()) {
                        fields[idx].toDoubleOrNull()?.let { valDouble ->
                            fields[idx] = String.format("%.2f", valDouble + (iteration * 10.50))
                                .replace(",", ".")
                        }
                    }
                }

                headerMap["taxa_juros"]?.let { idx ->
                    if (idx < fields.size && fields[idx].isNotEmpty()) {
                        fields[idx].toDoubleOrNull()?.let { valDouble ->
                            fields[idx] = String.format("%.4f", valDouble + (random.nextDouble() * 0.05))
                                .replace(",", ".")
                        }
                    }
                }

                // D) INTEGER (prazo_carencia, prazo_amortizacao)
                headerMap["prazo_carencia"]?.let { idx ->
                    if (idx < fields.size && fields[idx].isNotEmpty()) {
                        fields[idx].toIntOrNull()?.let { valInt ->
                            fields[idx] = (valInt + (iteration % 3)).toString()
                        }
                    }
                }

                headerMap["prazo_amortizacao"]?.let { idx ->
                    if (idx < fields.size && fields[idx].isNotEmpty()) {
                        fields[idx].toIntOrNull()?.let { valInt ->
                            fields[idx] = (valInt + (iteration % 6)).toString()
                        }
                    }
                }

                // Escrever a linha formatada no arquivo (com garantia de 1 linha por registro)
                writer.write(formatCsvRow(fields))
                writer.newLine()
                totalRowsWritten++
            }

            // Flush periódico para atualizar a medição física do arquivo no disco
            writer.flush()
        }

        writer.close()
    }

    println("\n--- PROCESSO CONCLUÍDO COM SUCESSO! ---")
    println("Total de arquivos gerados: $totalFilesNeeded")
    println("Total de registros gerados: $totalRowsWritten")
}

// --- FUNÇÕES AUXILIARES DE FORMATAÇÃO ---

/**
 * Formata um campo isolado de CSV adicionando aspas caso contenha vírgulas ou aspas literais.
 */
private fun formatField(field: String): String {
    return if (field.contains(",") || field.contains("\"")) {
        "\"${field.replace("\"", "\"\"")}\""
    } else {
        field
    }
}

/**
 * Une a lista de campos em uma string CSV válida sem quebras de linha.
 */
private fun formatCsvRow(fields: List<String>): String {
    return fields.joinToString(",") { formatField(it) }
}