package com.example.fundaciontextil.viewmodel

import com.example.fundaciontextil.data.model.*
import com.example.fundaciontextil.data.repository.*
import io.mockk.*
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class PerfilEmprendedoraViewModelTest : SupabaseViewModelTest() {
    @Test fun carga_registra_y_actualiza_fotos() = runTest {
        val emprendedora = EmprendedoraRemote("e-1", "12345678-5", "María", "González", email = "maria@example.com", fotoUrl = "perfiles/u1/antes.jpg")
        val taller = EmprendimientoRemote("t-1", "e-1", "Taller Raíz", fotoUrl = "emprendimientos/t-1/antes.jpg")
        coEvery { anyConstructed<EmprendedoraRepositoryRemote>().obtenerEmprendedoraActual() } returns emprendedora
        coEvery { anyConstructed<EmprendedoraRepositoryRemote>().actualizarFotoEmprendedora(any()) } answers { emprendedora.copy(fotoUrl = firstArg()) }
        coEvery { anyConstructed<EmprendimientoRepositoryRemote>().obtenerPorEmprendedoraId("e-1") } returns null
        coEvery { anyConstructed<EmprendimientoRepositoryRemote>().registrarEmprendimiento(any()) } returns taller
        coEvery { anyConstructed<EmprendimientoRepositoryRemote>().actualizarFotoEmprendimiento(any(), any()) } answers { taller.copy(fotoUrl = secondArg()) }
        every { anyConstructed<AuthRepositoryRemote>().obtenerUsuarioId() } returns "u1"
        coEvery { anyConstructed<StorageRepositoryRemote>().obtenerUrlFirmada(any()) } answers { "https://signed/${firstArg<String>()}" }
        coEvery { anyConstructed<StorageRepositoryRemote>().subirImagen(any(), any()) } answers { firstArg() }
        coEvery { anyConstructed<StorageRepositoryRemote>().eliminarImagen(any()) } returns Unit

        val vm = PerfilEmprendedoraViewModel()
        assertNull(vm.emprendedora.value); assertNull(vm.emprendimiento.value)
        assertFalse(vm.cargando.value); assertNull(vm.error.value); assertFalse(vm.guardando.value)
        assertNull(vm.errorRegistro.value); assertNull(vm.fotoUrl.value); assertFalse(vm.subiendoFoto.value)
        assertNull(vm.errorFoto.value); assertNull(vm.fotoEmprendimientoUrl.value)
        assertFalse(vm.subiendoFotoEmprendimiento.value); assertNull(vm.errorFotoEmprendimiento.value)
        vm.registrarEmprendimiento("Taller", "Textil", "Costura", "RM", "Santiago", "Descripción")
        assertEquals("Debes cargar tu perfil primero", vm.errorRegistro.value)
        vm.limpiarErrorRegistro(); assertNull(vm.errorRegistro.value)
        vm.cargarPerfil(); advanceUntilIdle()
        assertEquals(emprendedora, vm.emprendedora.value)
        assertEquals("https://signed/perfiles/u1/antes.jpg", vm.fotoUrl.value)
        assertNull(vm.emprendimiento.value); assertFalse(vm.cargando.value); assertNull(vm.error.value)

        vm.subirFoto(byteArrayOf(1), "jpg"); advanceUntilIdle()
        assertTrue(vm.emprendedora.value!!.fotoUrl!!.endsWith(".jpg"))
        assertFalse(vm.subiendoFoto.value); assertNull(vm.errorFoto.value)
        vm.registrarEmprendimiento("Taller", "Textil", "Costura", "RM", "Santiago", "Descripción")
        advanceUntilIdle()
        assertEquals(taller, vm.emprendimiento.value); assertFalse(vm.guardando.value)
        vm.subirFotoEmprendimiento(byteArrayOf(1), "jpg"); advanceUntilIdle()
        assertTrue(vm.emprendimiento.value!!.fotoUrl!!.endsWith(".jpg"))
        assertTrue(vm.fotoEmprendimientoUrl.value!!.startsWith("https://signed/"))
        assertFalse(vm.subiendoFotoEmprendimiento.value); assertNull(vm.errorFotoEmprendimiento.value)
    }
}
