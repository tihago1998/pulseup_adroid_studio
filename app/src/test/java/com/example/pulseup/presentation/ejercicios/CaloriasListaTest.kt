package com.example.pulseup.presentation.ejercicios

import com.example.pulseup.data.mapper.aPagina
import com.example.pulseup.data.remote.dto.EjerciciosListaResponse
import com.example.pulseup.domain.Resultado
import com.example.pulseup.domain.model.FiltroCatalogo
import com.example.pulseup.domain.model.PaginaEjercicios
import com.example.pulseup.domain.model.ResumenRecomendacion
import com.google.gson.Gson
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Calorías y recomendación en la lista del catálogo (GET api/ejercicios/ con recomendacion_resumen). */
@OptIn(ExperimentalCoroutinesApi::class)
class CaloriasListaTest {

    @get:Rule
    val main = ReglaMainDispatcher()

    private fun pagina(json: String): PaginaEjercicios =
        Gson().fromJson(json, EjerciciosListaResponse::class.java).aPagina("http://servidor:5050/")

    // JSON reales del informe del backend (recortados)
    private val conPerfil = """{
      "calorias_nota": "Estimación aproximada: el gasto real varía según la persona y la intensidad.",
      "items": [
        {"id": 135, "nombre": "Abdominal bicicleta", "grupo_muscular": "abdomen", "nivel": "principiante",
         "recomendacion_resumen": {"calorias_aprox": 30, "descanso_seg": 60, "nivel": "intermedio", "peso_kg": null,
           "precaucion": null, "repeticiones": "18", "series": 4, "unidad": "repeticiones"}},
        {"id": 12, "nombre": "Dominadas", "grupo_muscular": "espalda", "nivel": "avanzado",
         "recomendacion_resumen": {"calorias_aprox": 15, "descanso_seg": 60, "nivel": "principiante", "peso_kg": null,
           "precaucion": "Es un ejercicio de técnica avanzada: empieza con poca carga.", "repeticiones": "4", "series": 3,
           "unidad": "repeticiones"}}
      ],
      "limit": 2, "offset": 0, "recomendacion_motivo": null, "total": 150
    }"""

    private val sinPerfil = """{
      "calorias_nota": "Estimación aproximada: el gasto real varía según la persona y la intensidad.",
      "items": [{"id": 135, "nombre": "Abdominal bicicleta", "grupo_muscular": "abdomen", "recomendacion_resumen": null}],
      "recomendacion_motivo": "Completa tu perfil físico para ver tu recomendación y tus calorías",
      "total": 150
    }"""

    // ---------- Mapeo ----------

    @Test
    fun `con perfil se leen las calorias y el resumen`() {
        val p = pagina(conPerfil)
        val r = p.ejercicios[0].resumen!!
        assertEquals(30, r.caloriasAprox)
        assertEquals(4, r.series)
        assertEquals("18", r.repeticiones)
        assertEquals("repeticiones", r.unidad)
        assertEquals(60, r.descansoSeg)
        assertNull(r.pesoKg)
        assertNull(r.precaucion)
        assertEquals("Es un ejercicio de técnica avanzada: empieza con poca carga.", p.ejercicios[1].resumen!!.precaucion)
        assertNull(p.motivoSinRecomendacion)
        assertEquals("Estimación aproximada: el gasto real varía según la persona y la intensidad.", p.notaCalorias)
        assertEquals(150, p.total)
    }

    @Test
    fun `sin perfil el resumen es null y llega el motivo`() {
        val p = pagina(sinPerfil)
        assertNull(p.ejercicios[0].resumen)
        assertEquals("Completa tu perfil físico para ver tu recomendación y tus calorías", p.motivoSinRecomendacion)
    }

    @Test
    fun `respuesta vieja sin los campos nuevos sigue funcionando`() {
        val p = pagina("""{"ejercicios":[{"id":1,"nombre":"Sentadilla","grupo_muscular":"cuadriceps"}],"total":1}""")
        assertNull(p.ejercicios[0].resumen)
        assertNull(p.motivoSinRecomendacion)
        assertNull(p.notaCalorias)
    }

    @Test
    fun `campos nulos, vacios o en cero se toleran`() {
        val p = pagina("""{"items":[{"id":1,"recomendacion_resumen":{"calorias_aprox":0,"series":null,
            "repeticiones":"","unidad":null,"precaucion":" ","peso_kg":0}}],"recomendacion_motivo":"","calorias_nota":""}""")
        val r = p.ejercicios[0].resumen!!
        assertNull(r.caloriasAprox) // 0 kcal no se muestra como cifra
        assertNull(r.series)
        assertNull(r.repeticiones)
        assertEquals("repeticiones", r.unidad)
        assertNull(r.precaucion)
        assertNull(r.pesoKg)
        assertNull(p.motivoSinRecomendacion)
        assertNull(p.notaCalorias)
    }

    // ---------- Textos ----------

    private fun resumen(
        series: Int? = 4, repeticiones: String? = "18", unidad: String = "repeticiones",
        descanso: Int? = 60, peso: Double? = null, kcal: Int? = 30, precaucion: String? = null
    ) = ResumenRecomendacion(series, repeticiones, unidad, descanso, peso, "intermedio", kcal, precaucion)

    @Test
    fun `con datos muestra la recomendacion y las calorias`() {
        val t = textosResumenEjercicio(resumen(), sinPerfil = false)
        assertEquals("Para ti: 4 × 18 · descanso 1 min", t.recomendacion)
        assertEquals("≈ 30 kcal", t.calorias)
        assertNull(t.precaucion)
    }

    @Test
    fun `con peso, segundos, minutos y rangos`() {
        assertEquals("Para ti: 3 × 10 · 72,5 kg · descanso 2 min 30 s",
            textoRecomendacionBreve(resumen(series = 3, repeticiones = "10", descanso = 150, peso = 72.5)))
        assertEquals("Para ti: 3 × 30 s · descanso 45 s",
            textoRecomendacionBreve(resumen(series = 3, repeticiones = "30", unidad = "segundos", descanso = 45)))
        assertEquals("Para ti: 35 min",
            textoRecomendacionBreve(resumen(series = 1, repeticiones = "35", unidad = "minutos", descanso = 0)))
        assertEquals("Para ti: 3 × 8–12",
            textoRecomendacionBreve(resumen(series = 3, repeticiones = "8-12", descanso = null)))
    }

    @Test
    fun `con resumen sin calorias explica que no hay estimacion`() {
        val t = textosResumenEjercicio(resumen(kcal = null), sinPerfil = false)
        assertEquals("Calorías: sin estimación para este ejercicio", t.calorias)
        assertEquals("Para ti: 4 × 18 · descanso 1 min", t.recomendacion)
    }

    @Test
    fun `sin perfil pide completarlo en vez de mostrar cero`() {
        val t = textosResumenEjercicio(null, sinPerfil = true)
        assertNull(t.recomendacion)
        assertEquals("Completa tu perfil para ver tus calorías", t.calorias)
        assertFalse(t.calorias.contains("0"))
    }

    @Test
    fun `con perfil pero sin regla para el ejercicio`() {
        val t = textosResumenEjercicio(null, sinPerfil = false)
        assertEquals("Aún no hay recomendación para este ejercicio", t.calorias)
    }

    @Test
    fun `datos incompletos no arman la linea de recomendacion`() {
        assertNull(textoRecomendacionBreve(resumen(series = null)))
        assertNull(textoRecomendacionBreve(resumen(repeticiones = null)))
        assertEquals("Para ti: 30 min", textoRecomendacionBreve(resumen(series = null, repeticiones = "30", unidad = "minutos", descanso = null)))
    }

    @Test
    fun `la precaucion se pasa tal cual`() {
        assertEquals("Empieza con poca carga.", textosResumenEjercicio(resumen(precaucion = "Empieza con poca carga."), false).precaucion)
    }

    @Test
    fun `nombres de grupos musculares con tilde sin cambiar el valor del filtro`() {
        assertEquals("Bíceps", nombreGrupoMuscular("biceps"))
        assertEquals("Tríceps", nombreGrupoMuscular("triceps"))
        assertEquals("Glúteos", nombreGrupoMuscular("gluteos"))
        assertEquals("Cuádriceps", nombreGrupoMuscular("cuadriceps"))
        assertEquals("Cuerpo completo", nombreGrupoMuscular("cuerpo completo"))
        assertEquals("Pecho", nombreGrupoMuscular("pecho"))
    }

    // ---------- ViewModel ----------

    @Test
    fun `el catalogo guarda el motivo y la nota de la primera pagina`() = runTest(main.dispatcher) {
        val repo = object : EjerciciosFalsoBase() {
            override suspend fun buscar(filtro: FiltroCatalogo, limit: Int, offset: Int) =
                Resultado.Exito(pagina(sinPerfil))
        }
        val vm = EjerciciosViewModel(repo)
        advanceUntilIdle()
        assertTrue(vm.estado.value.sinPerfil)
        assertEquals("Completa tu perfil físico para ver tu recomendación y tus calorías", vm.estado.value.motivoSinRecomendacion)
        assertEquals("Estimación aproximada: el gasto real varía según la persona y la intensidad.", vm.estado.value.notaCalorias)
    }

    @Test
    fun `con perfil no hay motivo`() = runTest(main.dispatcher) {
        val repo = object : EjerciciosFalsoBase() {
            override suspend fun buscar(filtro: FiltroCatalogo, limit: Int, offset: Int) =
                Resultado.Exito(pagina(conPerfil))
        }
        val vm = EjerciciosViewModel(repo)
        advanceUntilIdle()
        assertFalse(vm.estado.value.sinPerfil)
        assertEquals(30, vm.estado.value.ejercicios[0].resumen!!.caloriasAprox)
    }
}

/** Base abierta para sobreescribir solo buscar(). */
open class EjerciciosFalsoBase : com.example.pulseup.domain.repository.EjerciciosRepository by EjerciciosFalso()
