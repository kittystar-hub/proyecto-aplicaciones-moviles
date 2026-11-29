package com.example.fundaciontextil.viewmodel

import com.example.fundaciontextil.data.model.ClienteRemote
import com.example.fundaciontextil.data.repository.*
import io.mockk.*
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class PerfilClienteViewModelTest : SupabaseViewModelTest() {
    @Test fun carga_perfil_foto_y_estados() = runTest {
        val cliente = ClienteRemote("c-1", "Ana", "Pérez", "ana@example.com", fotoUrl = "perfiles/u1/foto.jpg")
        coEvery { anyConstructed<ClienteRepositoryRemote>().obtenerClienteActual() } returns cliente
        coEvery { anyConstructed<ClienteRepositoryRemote>().actualizarFotoCliente(any()) } answers { cliente.copy(fotoUrl = firstArg()) }
        every { anyConstructed<AuthRepositoryRemote>().obtenerUsuarioId() } returns "u1"
        coEvery { anyConstructed<StorageRepositoryRemote>().obtenerUrlFirmada(any()) } answers { "https://signed/${firstArg<String>()}" }
        coEvery { anyConstructed<StorageRepositoryRemote>().subirImagen(any(), any()) } answers { firstArg() }
        coEvery { anyConstructed<StorageRepositoryRemote>().eliminarImagen(any()) } returns Unit

        val vm = PerfilClienteViewModel()
        assertNull(vm.cliente.value); assertFalse(vm.cargando.value); assertNull(vm.error.value)
        assertNull(vm.fotoUrl.value); assertFalse(vm.subiendoFoto.value); assertNull(vm.errorFoto.value)
        vm.subirFoto(byteArrayOf(1), "jpg")
        assertEquals("Debes cargar tu perfil primero", vm.errorFoto.value)
        vm.cargarPerfil(); advanceUntilIdle()
        assertEquals(cliente, vm.cliente.value)
        assertEquals("https://signed/perfiles/u1/foto.jpg", vm.fotoUrl.value)
        assertFalse(vm.cargando.value); assertNull(vm.error.value); assertNull(vm.errorFoto.value)
        vm.subirFoto(byteArrayOf(1), "gif"); assertEquals("Formato de imagen no permitido", vm.errorFoto.value)
        vm.subirFoto(byteArrayOf(1), "jpg"); advanceUntilIdle()
        assertTrue(vm.cliente.value!!.fotoUrl!!.endsWith(".jpg"))
        assertFalse(vm.subiendoFoto.value)
        coVerify { anyConstructed<ClienteRepositoryRemote>().actualizarFotoCliente(match { it.endsWith(".jpg") }) }
    }
}
