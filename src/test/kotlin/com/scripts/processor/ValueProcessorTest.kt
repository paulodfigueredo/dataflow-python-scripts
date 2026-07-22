package com.scripts.processor

import kotlin.test.Test
import kotlin.test.assertEquals

class ValueProcessorTest {

    @Test
    fun `processa valores do tipo string`() {
        assertEquals("Nome", ValueProcessor.process("S-Nome"))
    }

    @Test
    fun `processa valores numericos com arredondamento half up`() {
        assertEquals("25.50", ValueProcessor.process("N-25.5"))
        assertEquals("2500.50", ValueProcessor.process("N-2500.5"))
        assertEquals("10.00", ValueProcessor.process("N-10"))
    }

    @Test
    fun `processa valores de data em epoch millis`() {
        assertEquals(1_672_567_200_000L, ValueProcessor.process("D-2023-01-01T10:00:00Z"))
    }

    @Test
    fun `retorna valor bruto quando nao possui prefixo`() {
        assertEquals("valor", ValueProcessor.process("valor"))
    }
}
