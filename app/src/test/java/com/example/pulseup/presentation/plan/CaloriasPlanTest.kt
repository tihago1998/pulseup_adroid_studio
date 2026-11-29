package com.example.pulseup.presentation.plan

import com.example.pulseup.data.mapper.aDominio
import com.example.pulseup.data.remote.dto.CalendarioResponse
import com.example.pulseup.data.remote.dto.PlanResponse
import com.example.pulseup.domain.Resultado
import com.example.pulseup.domain.model.DiaPlan
import com.example.pulseup.domain.model.NuevoPerfilFisico
import com.example.pulseup.domain.model.PerfilFisico
import com.example.pulseup.domain.model.RutinaPlan
import com.example.pulseup.domain.repository.PerfilFisicoRepository
import com.example.pulseup.presentation.ejercicios.EjerciciosFalso
import com.example.pulseup.presentation.ejercicios.ReglaMainDispatcher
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

/** Calorías en el plan del día, en el plan semanal y en el calendario. */
@OptIn(ExperimentalCoroutinesApi::class)
class CaloriasPlanTest {

    @get:Rule
    val main = ReglaMainDispatcher()

    // ---------- Suma (función pura) ----------

    @Test
    fun `con datos usa el total del backend`() {
        assertEquals(TotalCalorias.Estimado(50, parcial = false), totalCaloriasDia(listOf(35, 15), 50, sinPerfil = false))
    }

    @Test
    fun `sin total del backend suma en el front`() {
        assertEquals(TotalCalorias.Estimado(180, parcial = false), totalCaloriasDia(listOf(100, 50, 30), null, false))
    }

    @Test
    fun `nulos no cuentan y el total es parcial`() {
        assertEquals(TotalCalorias.Estimado(150, parcial = true), totalCaloriasDia(listOf(100, null, 50), null, false))
        assertEquals(TotalCalorias.Estimado(150, parcial = true), totalCaloriasDia(listOf(100, null, 50), 150, false))
    }

    @Test
    fun `ceros cuentan como sin estimacion, nunca como 0 kcal`() {
        assertEquals(TotalCalorias.Estimado(40, parcial = true), totalCaloriasDia(listOf(0, 40), 0, false))
        assertEquals(TotalCalorias.SinEstimacion, totalCaloriasDia(listOf(0, 0), 0, false))
    }

    @Test
    fun `todo nulo sin perfil pide completarlo, con perfil dice sin estimacion`() {
        assertEquals(TotalCalorias.SinPerfil, totalCaloriasDia(listOf(null, null), null, sinPerfil = true))
        assertEquals(TotalCalorias.SinEstimacion, totalCaloriasDia(listOf(null, null), null, sinPerfil = false))
    }

    @Test
    fun `vacio no muestra nada`() {
        assertEquals(TotalCalorias.SinEjercicios, totalCaloriasDia(emptyList(), null, false))
        assertEquals(TotalCalorias.SinEjercicios, totalCaloriasDia(emptyList(), 120, true))
        assertNull(textoTotalCalorias(TotalCalorias.SinEjercicios))
    }

    @Test
    fun `textos del total`() {
        assertEquals("≈ 180 kcal", textoTotalCalorias(TotalCalorias.Estimado(180, false)))
        assertEquals("≈ 150 kcal (parcial)", textoTotalCalorias(TotalCalorias.Estimado(150, true)))
        assertEquals("Completa tu perfil para ver tus calorías", textoTotalCalorias(TotalCalorias.SinPerfil))
        assertEquals("Sin estimación de calorías", textoTotalCalorias(TotalCalorias.SinEstimacion))
    }

    @Test
    fun `texto de cada ejercicio`() {
        assertEquals("≈ 30 kcal", textoCaloriasEjercicio(30, sinPerfil = false))
        assertEquals("Sin estimación de calorías", textoCaloriasEjercicio(null, sinPerfil = false))
        assertEquals("Sin estimación de calorías", textoCaloriasEjercicio(0, sinPerfil = false))
        assertNull(textoCaloriasEjercicio(null, sinPerfil = true))
    }

    @Test
    fun `la insignia va en la misma fila solo si cabe`() {
        assertTrue(insigniaEnLaMismaFila(anchoChips = 200, anchoInsignia = 100, separacion = 8, anchoDisponible = 308))
        assertFalse(insigniaEnLaMismaFila(anchoChips = 201, anchoInsignia = 100, separacion = 8, anchoDisponible = 308))
        assertTrue(insigniaEnLaMismaFila(anchoChips = 0, anchoInsignia = 100, separacion = 8, anchoDisponible = 100))
    }

    @Test
    fun `vista semanal sin perfil no repite el aviso en cada dia`() {
        val dia = DiaPlan(1, "lunes", RutinaPlan(1, "Pecho", listOf("pecho")), listOf(ejercicioPlan(1)), null)
        assertNull(textoCaloriasDiaSemana(dia, sinPerfil = true))
        assertEquals("Sin estimación de calorías", textoCaloriasDiaSemana(dia, sinPerfil = false))
        val conTotal = dia.copy(ejercicios = listOf(ejercicioPlan(1).copy(caloriasAprox = 35)), caloriasDiaAprox = 35)
        assertEquals("≈ 35 kcal", textoCaloriasDiaSemana(conTotal, sinPerfil = false))
        assertNull(textoCaloriasDiaSemana(DiaPlan(2, "martes", null), sinPerfil = false))
    }

    // ---------- Mapeo (JSON reales del informe del backend) ----------

    @Test
    fun `el plan trae las calorias de cada ejercicio y del dia`() {
        val json = """{"plan":[
          {"calorias_dia_aprox":50,"dia_semana":1,"nombre_dia":"lunes","rutina":{"id":8,"nombre":"Lunes · pecho","grupos_musculares":["abdomen","pecho"]},
           "ejercicios":[{"calorias_aprox":35,"item_id":36,"ejercicio_id":3,"nombre":"Press de banca con barra","series":3,"repeticiones":"10","unidad":"repeticiones","descanso_seg":60},
                         {"calorias_aprox":15,"item_id":37,"ejercicio_id":41,"nombre":"Plancha","series":3,"repeticiones":"30","unidad":"segundos","descanso_seg":45}]},
          {"calorias_dia_aprox":null,"dia_semana":2,"nombre_dia":"martes","rutina":null,"ejercicios":[]},
          {"dia_semana":3,"nombre_dia":"miércoles","rutina":null}
        ]}"""
        val dias = Gson().fromJson(json, PlanResponse::class.java).plan!!.map { it.aDominio() }
        assertEquals(50, dias[0].caloriasDiaAprox)
        assertEquals(listOf(35, 15), dias[0].ejercicios.map { it.caloriasAprox })
        assertNull(dias[1].caloriasDiaAprox)
        assertNull(dias[2].caloriasDiaAprox) // respuesta sin el campo
    }

    @Test
    fun `cero del backend se lee como sin estimacion`() {
        val json = """{"plan":[{"calorias_dia_aprox":0,"dia_semana":1,"ejercicios":[{"calorias_aprox":0,"item_id":1}]}]}"""
        val dia = Gson().fromJson(json, PlanResponse::class.java).plan!![0].aDominio()
        assertNull(dia.caloriasDiaAprox)
        assertNull(dia.ejercicios[0].caloriasAprox)
    }

    @Test
    fun `el calendario trae las calorias guardadas del dia cumplido`() {
        val json = """{"dias":[{"calorias_aprox":50,"dia_semana":1,"estado":"cumplido","fecha":"2026-11-16"},
            {"calorias_aprox":null,"dia_semana":2,"estado":"descanso","fecha":"2026-11-17"}],"mes":"2026-11","racha":{"actual":1,"mejor":1}}"""
        val mes = Gson().fromJson(json, CalendarioResponse::class.java).aDominio()
        assertEquals(50, mes.dias[0].caloriasAprox)
        assertNull(mes.dias[1].caloriasAprox)
    }

    // ---------- El total se actualiza tras cada cambio ----------

    private class PerfilFijo(private val tiene: Boolean) : PerfilFisicoRepository {
        override suspend fun obtener(): Resultado<PerfilFisico?> =
            Resultado.Exito(if (tiene) PerfilFisico("1998-03-10", 28, "hombre", 80.0, 175.0, "intermedio", "") else null)
        override suspend fun guardar(nuevo: NuevoPerfilFisico) = Resultado.Fallo("no se usa")
        override suspend fun eliminar() = Resultado.Fallo("no se usa")
    }

    private fun diaLunes(vararg kcal: Int?, total: Int?) = DiaPlan(
        1, "lunes", RutinaPlan(101, "Rutina 1", listOf("pecho")),
        kcal.mapIndexed { i, k -> ejercicioPlan(i + 1).copy(caloriasAprox = k) }, total
    )

    @Test
    fun `el total del dia se vuelve a leer del backend al quitar un ejercicio`() = runTest(main.dispatcher) {
        val plan = PlanFalso().apply { dias = dias.map { if (it.diaSemana == 1) diaLunes(35, 15, total = 50) else it } }
        val vm = PlanDiaViewModel(plan, EjerciciosFalso(), 1, PerfilFijo(true))
        advanceUntilIdle()
        assertEquals(TotalCalorias.Estimado(50, false), vm.estado.value.totalCalorias)

        // El backend, tras quitar, responde el día con el total nuevo
        plan.dias = plan.dias.map { if (it.diaSemana == 1) diaLunes(35, total = 35) else it }
        vm.pedirQuitar(vm.estado.value.ejercicios[1])
        vm.confirmarQuitar()
        advanceUntilIdle()

        assertEquals(TotalCalorias.Estimado(35, false), vm.estado.value.totalCalorias)
    }

    @Test
    fun `sin perfil fisico la insignia pide completarlo`() = runTest(main.dispatcher) {
        val plan = PlanFalso().apply { dias = dias.map { if (it.diaSemana == 1) diaLunes(null, null, total = null) else it } }
        val vm = PlanDiaViewModel(plan, EjerciciosFalso(), 1, PerfilFijo(false))
        advanceUntilIdle()
        assertTrue(vm.estado.value.sinPerfil)
        assertEquals("Completa tu perfil para ver tus calorías", textoTotalCalorias(vm.estado.value.totalCalorias))
    }

    @Test
    fun `con perfil y sin estimaciones no se culpa al perfil`() = runTest(main.dispatcher) {
        val plan = PlanFalso().apply { dias = dias.map { if (it.diaSemana == 1) diaLunes(null, total = null) else it } }
        val vm = PlanDiaViewModel(plan, EjerciciosFalso(), 1, PerfilFijo(true))
        advanceUntilIdle()
        assertFalse(vm.estado.value.sinPerfil)
        assertEquals(TotalCalorias.SinEstimacion, vm.estado.value.totalCalorias)
    }
}
