package com.scripts.generator

import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.outputStream

class DatasetGenerator {

    fun generate(outputFiles: Map<Path, Long>) {
        val lineBytes = BASE_LINES.toByteArray(Charsets.UTF_8)
        val chunkMultiplier = (CHUNK_SIZE_BYTES / lineBytes.size).coerceAtLeast(1)
        val chunk = ByteArray(lineBytes.size * chunkMultiplier) { index ->
            lineBytes[index % lineBytes.size]
        }

        outputFiles.forEach { (outputPath, targetSize) ->
            println("Gerando $outputPath...")
            outputPath.parent?.createDirectories()

            var bytesWritten = 0L
            outputPath.outputStream().buffered().use { output ->
                while (bytesWritten < targetSize) {
                    val remaining = (targetSize - bytesWritten).toInt()
                    if (remaining < chunk.size) {
                        output.write(chunk, 0, remaining)
                        bytesWritten += remaining
                    } else {
                        output.write(chunk)
                        bytesWritten += chunk.size
                    }
                }
            }

            println("-> $outputPath concluído!")
        }
    }

    fun generateBatch(
        outputDirectory: Path,
        fileCount: Int,
        targetSizeBytes: Long,
        fileNamePattern: (Int) -> String = { index -> "${index}_dataset_1GB.csv" },
    ) {
        val outputFiles = (0 until fileCount).associate { index ->
            outputDirectory.resolve(fileNamePattern(index)) to targetSizeBytes
        }
        generate(outputFiles)
    }

    companion object {
        private const val CHUNK_SIZE_BYTES = 10 * 1024 * 1024
        private const val ONE_GB = 1024L * 1024L * 1024L

        private val BASE_LINES = """
            S-Nome,N-10,D-2023-01-01T10:00:00Z,S-Cidade,N-5,S-Ativo,D-2022-12-31T23:59:59Z,N-100,S-TipoA,N-1,D-2020-06-15T08:30:00Z
            S-Joao,N-25.5,D-2021-03-10T14:20:00Z,S-Salvador,N-2,S-Sim,D-2021-03-10T14:20:00Z,N-2500.5,S-User,N-0,D-2019-01-01T00:00:00Z
            S-Maria,N-30,D-2020-07-21T09:00:00Z,S-SaoPaulo,N-3,S-Nao,D-2020-07-21T09:00:00Z,N-3200,S-Admin,N-1,D-2018-05-20T12:00:00Z
            S-Carlos,N-18,D-2022-11-05T18:45:00Z,S-Rio,N-1,S-Sim,D-2022-11-05T18:45:00Z,N-1800.75,S-Guest,N-0,D-2022-01-01T00:00:00Z
            S-Ana,N-42,D-2019-02-14T07:10:00Z,S-Curitiba,N-4,S-Sim,D-2019-02-14T07:10:00Z,N-4100,S-User,N-1,D-2017-09-09T15:45:00Z
            S-Bruno,N-36,D-2021-08-30T22:00:00Z,S-Fortaleza,N-2,S-Nao,D-2021-08-30T22:00:00Z,N-2900.9,S-User,N-0,D-2016-04-04T04:04:04Z
            S-Fernanda,N-27,D-2023-05-01T06:30:00Z,S-BeloHorizonte,N-3,S-Sim,D-2023-05-01T06:30:00Z,N-3500,S-Admin,N-1,D-2020-10-10T10:10:10Z
            S-Pedro,N-55,D-2018-12-12T12:12:12Z,S-Manaus,N-5,S-Nao,D-2018-12-12T12:12:12Z,N-5200.3,S-User,N-1,D-2015-07-07T07:07:07Z
            S-Juliana,N-22,D-2022-04-18T16:40:00Z,S-Recife,N-1,S-Sim,D-2022-04-18T16:40:00Z,N-2100,S-Guest,N-0,D-2021-01-01T00:00:00Z
            S-Rafael,N-39,D-2020-09-09T09:09:09Z,S-Natal,N-4,S-Sim,D-2020-09-09T09:09:09Z,N-3900.99,S-User,N-1,D-2019-03-03T03:03:03Z
            S-Lucia,N-48,D-2017-06-06T06:06:06Z,S-Goiania,N-2,S-Nao,D-2017-06-06T06:06:06Z,N-4700,S-Admin,N-1,D-2014-02-02T02:02:02Z
            S-Marcos,N-33,D-2021-11-11T11:11:11Z,S-Aracaju,N-3,S-Sim,D-2021-11-11T11:11:11Z,N-3300.1,S-User,N-0,D-2020-08-08T08:08:08Z
            S-Carla,N-29,D-2023-02-02T02:02:02Z,S-JoaoPessoa,N-2,S-Sim,D-2023-02-02T02:02:02Z,N-2800,S-Guest,N-1,D-2022-12-12T12:12:12Z
            S-Diego,N-41,D-2019-09-19T19:19:19Z,S-Teresina,N-4,S-Nao,D-2019-09-19T19:19:19Z,N-4000,S-User,N-0,D-2018-11-11T11:11:11Z
            S-Patricia,N-35,D-2020-01-20T20:20:20Z,S-Florianopolis,N-3,S-Sim,D-2020-01-20T20:20:20Z,N-3600.5,S-Admin,N-1,D-2017-03-03T03:03:03Z
            S-Renato,N-26,D-2022-06-06T06:06:06Z,S-PortoVelho,N-1,S-Nao,D-2022-06-06T06:06:06Z,N-2400,S-User,N-0,D-2021-04-04T04:04:04Z
            S-Sonia,N-50,D-2016-10-10T10:10:10Z,S-Maceio,N-5,S-Sim,D-2016-10-10T10:10:10Z,N-5000,S-Admin,N-1,D-2013-01-01T00:00:00Z
            S-Tiago,N-31,D-2023-07-07T07:07:07Z,S-Vitoria,N-2,S-Nao,D-2023-07-07T07:07:07Z,N-3100,S-User,N-0,D-2022-02-02T02:02:02Z
            S-Vanessa,N-44,D-2018-08-08T08:08:08Z,S-CampoGrande,N-4,S-Sim,D-2018-08-08T08:08:08Z,N-4400.4,S-Admin,N-1,D-2016-06-06T06:06:06Z
            S-William,N-28,D-2021-12-25T00:00:00Z,S-Roraima,N-2,S-Nao,D-2021-12-25T00:00:00Z,N-2700,S-User,N-0,D-2020-05-05T05:05:05Z
            S-Yasmin,N-19,D-2022-03-03T03:03:03Z,S-Amapa,N-1,S-Sim,D-2022-03-03T03:03:03Z,N-1900,S-Guest,N-1,D-2021-01-01T00:00:00Z
            S-Zeca,N-60,D-2015-05-05T05:05:05Z,S-Acre,N-5,S-Nao,D-2015-05-05T05:05:05Z,N-6000,S-Admin,N-1,D-2012-12-12T12:12:12Z
        """.trimIndent() + "\n"

        val defaultFileSizeBytes: Long = ONE_GB
    }
}
