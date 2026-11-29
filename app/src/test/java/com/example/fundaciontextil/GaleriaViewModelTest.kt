package com.example.fundaciontextil.viewmodel

import com.example.fundaciontextil.data.model.*
import com.example.fundaciontextil.data.repository.*
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class GaleriaViewModelTest : SupabaseViewModelTest() {
    @Test fun carga_agrega_elimina_y_valida_fotos() = runTest {
        val emprendimiento = EmprendimientoRemote("emp-1", "empr-1", "Taller")
        val emprendedora = EmprendedoraRemote("empr-1", "12345678-5", "María", "González", email = "maria@example.com")
        val foto = FotoProductoRemote("foto-1", "emp-1", "emprendimientos/emp-1/productos/a.jpg")
        coEvery { anyConstructed<FotoProductoRepositoryRemote>().obtenerFotosPorEmprendimiento("emp-1") } returns listOf(foto)
        coEvery { anyConstructed<FotoProductoRepositoryRemote>().obtenerFotoPorId("foto-1") } returns foto
        coEvery { anyConstructed<FotoProductoRepositoryRemote>().registrarFoto(any()) } returns foto
        coEvery { anyConstructed<FotoProductoRepositoryRemote>().eliminarFoto(any()) } returns Unit
        coEvery { anyConstructed<EmprendedoraRepositoryRemote>().obtenerEmprendedoraActual() } returns emprendedora
        coEvery { anyConstructed<EmprendimientoRepositoryRemote>().obtenerPorEmprendedoraId("empr-1") } returns emprendimiento
        coEvery { anyConstructed<StorageRepositoryRemote>().obtenerUrlFirmada(any()) } returns "https://signed/foto"
        coEvery { anyConstructed<StorageRepositoryRemote>().subirImagen(any(), any()) } answers { firstArg() }
        coEvery { anyConstructed<StorageRepositoryRemote>().eliminarImagen(any()) } returns Unit

        val vm = GaleriaViewModel()
        assertFalse(vm.cargando.value); assertFalse(vm.procesando.value)
        vm.cargarFotos("emp-1"); advanceUntilIdle()
        assertEquals(listOf(foto), vm.fotos.value)
        assertEquals("https://signed/foto", vm.urlsFotos.value["foto-1"])
        vm.agregarFoto("emp-1", byteArrayOf(), "jpg")
        assertEquals("La imagen está vacía.", vm.error.value)
        vm.agregarFoto("emp-1", byteArrayOf(1), "gif")
        assertEquals("Formato de imagen no permitido.", vm.error.value)
        vm.agregarFoto("emp-1", byteArrayOf(1), "JPG"); advanceUntilIdle()
        coVerify { anyConstructed<FotoProductoRepositoryRemote>().registrarFoto(match { it.emprendimientoId == "emp-1" && it.fotoUrl.endsWith(".jpg") }) }
        vm.eliminarFoto(foto); advanceUntilIdle()
        coVerify { anyConstructed<FotoProductoRepositoryRemote>().eliminarFoto("foto-1") }
        assertFalse(vm.procesando.value)
        vm.limpiarError(); assertNull(vm.error.value)
    }
}
