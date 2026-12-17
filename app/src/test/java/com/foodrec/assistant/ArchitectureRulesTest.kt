package com.foodrec.assistant

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Plan C8: a single module cannot stop domain from importing Android, so this test does. */
class ArchitectureRulesTest {

    private val forbidden = listOf("android.", "androidx.", "com.google.android.")

    @Test
    fun `domain does not import Android, Room or Compose`() {
        val domainDir = File("src/main/java/com/foodrec/assistant/domain")
        assertTrue("domain dir not found from ${File(".").absolutePath}", domainDir.isDirectory)

        val violations = domainDir.walkTopDown()
            .filter { it.isFile && it.extension in setOf("kt", "java") }
            .flatMap { file ->
                file.readLines().mapIndexedNotNull { i, line ->
                    val import = line.trim().removePrefix("import ").takeIf { line.trim().startsWith("import ") }
                    if (import != null && forbidden.any(import::startsWith)) "${file.path}:${i + 1} $import" else null
                }
            }
            .toList()

        assertTrue("domain must stay pure Kotlin:\n" + violations.joinToString("\n"), violations.isEmpty())
    }
}
