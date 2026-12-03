package com.sebastianllano.holocron

import com.sebastianllano.holocron.data.model.PaginaPersonajes
import com.sebastianllano.holocron.data.model.Personaje
import com.sebastianllano.holocron.ui.detalle.DetalleViewModel
import com.sebastianllano.holocron.ui.personajes.PersonajesUiState
import com.sebastianllano.holocron.ui.personajes.PersonajesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PersonajesViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var fake: FakeRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        fake = FakeRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargaInicial_emiteSuccess() = runTest(dispatcher) {
        val vm = PersonajesViewModel(fake)
        advanceUntilIdle()

        val estado = vm.uiState.value
        assertTrue(estado is PersonajesUiState.Success)
        estado as PersonajesUiState.Success
        assertEquals(1, estado.personajes.size)
        assertTrue(estado.hayMas)
    }

    @Test
    fun busquedaSinResultados_emiteEmpty() = runTest(dispatcher) {
        val vm = PersonajesViewModel(fake)
        advanceUntilIdle()

        fake.respuestaBusqueda = Result.success(emptyList())
        vm.buscar("  xyz  ")
        advanceUntilIdle()

        assertEquals(PersonajesUiState.Empty("xyz"), vm.uiState.value)
    }

    @Test
    fun fallaDeRed_emiteErrorConMensajeDeConexion() = runTest(dispatcher) {
        fake.respuestaPagina = Result.failure(FakeRepository.sinInternet())
        val vm = PersonajesViewModel(fake)
        advanceUntilIdle()

        val estado = vm.uiState.value
        assertTrue(estado is PersonajesUiState.Error)
        assertTrue((estado as PersonajesUiState.Error).mensaje.contains("Sin conexión"))
    }

    @Test
    fun reintentar_trasError_cargaLaLista() = runTest(dispatcher) {
        fake.respuestaPagina = Result.failure(FakeRepository.sinInternet())
        val vm = PersonajesViewModel(fake)
        advanceUntilIdle()

        fake.respuestaPagina = Result.success(
            PaginaPersonajes(listOf(Personaje(1, "Luke Skywalker", "male", "")), hayMas = false)
        )
        vm.reintentar()
        advanceUntilIdle()

        assertTrue(vm.uiState.value is PersonajesUiState.Success)
    }

    @Test
    fun errorAlPaginar_conservaLaLista() = runTest(dispatcher) {
        val vm = PersonajesViewModel(fake)
        advanceUntilIdle()

        fake.respuestaPagina = Result.failure(FakeRepository.sinInternet())
        vm.cargarMas()
        advanceUntilIdle()

        val estado = vm.uiState.value as PersonajesUiState.Success
        assertEquals(1, estado.personajes.size)
        assertTrue(estado.errorPaginacion != null)
    }

    @Test
    fun detalle_noDuplicaPeticionAlLlamarDosVecesConMismoId() = runTest(dispatcher) {
        val vm = DetalleViewModel(fake)
        vm.cargar(1)
        vm.cargar(1) // simula el LaunchedEffect que se re-ejecuta al rotar
        advanceUntilIdle()

        assertEquals(1, fake.llamadasDetalle)
    }
}
