package com.scripts.file

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.name
import kotlin.io.path.nameWithoutExtension
import kotlin.io.path.extension

class FileCopier {

    fun copyAll(sourceDirectory: Path, destinationDirectory: Path): Int {
        val resolvedSource = sourceDirectory.toAbsolutePath().normalize()
        val resolvedDestination = destinationDirectory.toAbsolutePath().normalize()

        if (!Files.exists(resolvedSource) || !resolvedSource.isDirectory()) {
            println("Erro: A pasta de origem '$resolvedSource' não existe.")
            return 0
        }

        if (!resolvedDestination.exists()) {
            resolvedDestination.createDirectories()
            println("Pasta de destino criada: $resolvedDestination")
        }

        var copiedFiles = 0

        Files.walk(resolvedSource).use { paths ->
            paths.forEach { currentPath ->
                if (currentPath == resolvedDestination || currentPath.startsWith(resolvedDestination)) {
                    return@forEach
                }

                if (Files.isRegularFile(currentPath)) {
                    val destinationFile = resolveUniqueDestination(resolvedDestination, currentPath.fileName.toString())

                    try {
                        Files.copy(
                            currentPath,
                            destinationFile,
                            StandardCopyOption.COPY_ATTRIBUTES,
                        )
                        copiedFiles++
                        println("Copiado: ${currentPath.name} -> ${destinationFile.name}")
                    } catch (exception: Exception) {
                        println("Erro ao copiar o arquivo ${currentPath.name}: $exception")
                    }
                }
            }
        }

        println("-".repeat(40))
        println("Processo concluído! $copiedFiles arquivo(s) COPIADO(S) para: $resolvedDestination")
        println("Suas pastas originais estão intactas.")

        return copiedFiles
    }

    private fun resolveUniqueDestination(destinationDirectory: Path, fileName: String): Path {
        var destinationFile = destinationDirectory.resolve(fileName)
        if (!destinationFile.exists()) {
            return destinationFile
        }

        val baseName = destinationFile.nameWithoutExtension
        val extension = destinationFile.extension.let { if (it.isEmpty()) "" else ".$it" }
        var counter = 1

        while (destinationFile.exists()) {
            destinationFile = destinationDirectory.resolve("${baseName}_$counter$extension")
            counter++
        }

        return destinationFile
    }
}
