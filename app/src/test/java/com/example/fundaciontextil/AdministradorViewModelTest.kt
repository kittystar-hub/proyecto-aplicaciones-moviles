package com.example.fundaciontextil.viewmodel

import com.example.fundaciontextil.data.model.*
import com.example.fundaciontextil.data.repository.AdministradorRepositoryRemote
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class AdministradorViewModelTest : SupabaseViewModelTest() {
    @Test fun carga_operaciones_y_validaciones() = runTest {
        val pendiente = EmprendimientoRemote("p-1", "empr-1", "Pendiente", estado = "pendiente")
        val aprobado = EmprendimientoRemote("a-1", "empr-1", "Aprobado", estado = "aprobado")
        val cliente = ClienteRemote("c-1", "Ana", "Pérez", "ana@example.com")
        val emprendedora = EmprendedoraRemote("e-1", "12345678-5", "María", "González", email = "maria@example.com")
        coEvery { anyConstructed<AdministradorRepositoryRemote>().obtenerEmprendimientos() } returns listOf(pendiente, aprobado)
        coEvery { anyConstructed<AdministradorRepositoryRemote>().obtenerClientes() } returns listOf(cliente)
        coEvery { anyConstructed<AdministradorRepositoryRemote>().obtenerEmprendedoras() } returns listOf(emprendedora)
        coEvery { anyConstructed<AdministradorRepositoryRemote>().obtenerAdministradores() } returns listOf(PerfilRemote("admin-1", "administrador"))
        coEvery { anyConstructed<AdministradorRepositoryRemote>().aprobarEmprendimiento(any()) } returns Unit
        coEvery { anyConstructed<AdministradorRepositoryRemote>().rechazarEmprendimiento(any(), any()) } returns Unit
        coEvery { anyConstructed<AdministradorRepositoryRemote>().eliminarEmprendimiento(any()) } returns Unit

        val vm = AdministradorViewModel()
        assertFalse(vm.cargando.value); assertFalse(vm.procesando.value)
        vm.cargarDatos(); advanceUntilIdle()
        assertEquals(listOf(pendiente), vm.solicitudes.value)
        assertEquals(listOf(aprobado), vm.emprendimientos.value)
        assertEquals(listOf(cliente), vm.clientes.value)
        assertEquals(listOf(emprendedora), vm.emprendedoras.value)
        assertEquals("admin-1", vm.administradores.value.single().id)
        assertFalse(vm.cargando.value)

        vm.rechazarEmprendimiento("p-1", " ")
        assertEquals("Debes indicar un motivo de rechazo.", vm.error.value)
        vm.limpiarError(); assertNull(vm.error.value)
        vm.aprobarEmprendimiento("p-1"); advanceUntilIdle()
        assertEquals("Emprendimiento aprobado correctamente.", vm.mensaje.value)
        vm.limpiarMensaje(); assertNull(vm.mensaje.value)
        vm.rechazarEmprendimiento("p-1", "Duplicado"); advanceUntilIdle()
        vm.eliminarEmprendimiento("a-1"); advanceUntilIdle()
        assertFalse(vm.procesando.value)
        coVerify { anyConstructed<AdministradorRepositoryRemote>().rechazarEmprendimiento("p-1", "Duplicado") }
        coVerify { anyConstructed<AdministradorRepositoryRemote>().eliminarEmprendimiento("a-1") }
    }
}
