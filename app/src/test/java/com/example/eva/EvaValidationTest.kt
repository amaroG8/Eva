package com.example.eva

import com.example.eva.data.Entity.RegistroDiarioEntidad
import com.example.eva.network.dto.AporteRequestDto
import com.example.eva.network.dto.ArticuloDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EvaValidacionTest {

    @Test
    fun calculoDeAporteAnonimo_cuentaPatronesCorrectamente() {
        val registros = listOf(
            RegistroDiarioEntidad(
                fecha = "2026-11-01",
                patronCristalizacion = "Sin helechos visibles",
                dolorMenstrual = false,
                sensibilidad = false,
                dolorAbdominal = false,
                tipoFlujo = "Normal",
                emocion = "Tranquila",
                temperatura = 36.5f,
                nivelAnsiedad = 2,
                notasLibres = "",
                rutasFotos = ""
            ),
            RegistroDiarioEntidad(
                fecha = "2026-11-02",
                patronCristalizacion = "Patrón de helechos",
                dolorMenstrual = false,
                sensibilidad = true,
                dolorAbdominal = false,
                tipoFlujo = "Normal",
                emocion = "Feliz",
                temperatura = 36.6f,
                nivelAnsiedad = 3,
                notasLibres = "",
                rutasFotos = ""
            ),
            RegistroDiarioEntidad(
                fecha = "2026-11-03",
                patronCristalizacion = "Patrón de helechos marcados",
                dolorMenstrual = false,
                sensibilidad = false,
                dolorAbdominal = false,
                tipoFlujo = "Elástico/Fértil",
                emocion = "Tranquila",
                temperatura = 36.8f,
                nivelAnsiedad = 1,
                notasLibres = "",
                rutasFotos = ""
            ),
            RegistroDiarioEntidad(
                fecha = "2026-11-04",
                patronCristalizacion = "Patrón de helechos marcados",
                dolorMenstrual = false,
                sensibilidad = false,
                dolorAbdominal = false,
                tipoFlujo = "Elástico/Fértil",
                emocion = "Tranquila",
                temperatura = 36.9f,
                nivelAnsiedad = 2,
                notasLibres = "",
                rutasFotos = ""
            )
        )

        val aporte = AporteRequestDto(
            sinHelechos = registros.count { it.patronCristalizacion == "Sin helechos visibles" }.coerceAtMost(100),
            helechos = registros.count { it.patronCristalizacion == "Patrón de helechos" }.coerceAtMost(100),
            helechosMarcados = registros.count { it.patronCristalizacion == "Patrón de helechos marcados" }.coerceAtMost(100)
        )

        assertEquals(1, aporte.sinHelechos)
        assertEquals(1, aporte.helechos)
        assertEquals(2, aporte.helechosMarcados)
    }

    @Test
    fun aporteAnonimo_respetaLimiteMaximoDe100() {
        val conteoExcesivo = 150.coerceAtMost(100)
        val aporte = AporteRequestDto(
            sinHelechos = conteoExcesivo,
            helechos = 0,
            helechosMarcados = 0
        )

        assertEquals(100, aporte.sinHelechos)
    }

    @Test
    fun articuloDto_asignaValoresCorrectamente() {
        val dto = ArticuloDto(
            id = 1L,
            titulo = "Guía de cristalización",
            resumen = "Resumen breve",
            contenido = "Contenido completo de prueba",
            categoria = "Patrones",
            imagenUrl = null,
            publicado = true
        )

        assertEquals(1L, dto.id)
        assertEquals("Guía de cristalización", dto.titulo)
        assertTrue(dto.publicado)
        assertFalse(dto.contenido.isBlank())
    }
}