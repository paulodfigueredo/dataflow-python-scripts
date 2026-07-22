package com.scripts

import com.scripts.generator.DatasetGenerator
import java.nio.file.Paths

fun main() {
    val outputDirectory = Paths.get("..", "100Arquivos").toAbsolutePath().normalize()

    DatasetGenerator().generateBatch(
        outputDirectory = outputDirectory,
        fileCount = 100,
        targetSizeBytes = DatasetGenerator.defaultFileSizeBytes,
    )
}
