package com.example.fundaciontextil.viewmodel

import com.example.fundaciontextil.data.model.EmprendimientoRemote
import com.example.fundaciontextil.data.repository.EmprendimientoRepositoryRemote
import com.example.fundaciontextil.data.repository.StorageRepositoryRemote
import io.mockk.coEvery
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class CatalogoViewModelTest : SupabaseViewModelTest() {
    @Test fun carga_emprendimientos_fotos_y_error() = runTest {
        val item = EmprendimientoRemote("1", "empr-1", "Taller Test", fotoUrl = "ruta/foto.jpg")
        coEvery { anyConstructed<EmprendimientoRepositoryRemote>().obtenerEmprendimientosAprobados() } returns listOf(item)
        coEvery { anyConstructed<StorageRepositoryRemote>().obtenerUrlFirmada("ruta/foto.jpg") } returns "https://signed/foto.jpg"
        val vm = CatalogoViewModel()
        advanceUntilIdle()
        assertEquals(listOf(item), vm.emprendimientos.value)
        assertEquals("https://signed/foto.jpg", vm.fotosEmprendimientos.value["1"])
        assertFalse(vm.cargando.value); assertNull(vm.error.value)
        vm.cargarEmprendimientos(); advanceUntilIdle()
        assertEquals(1, vm.emprendimientos.value.size)
    }

    @Test fun error_al_cargar_se_expone_en_el_estado() = runTest {
        coEvery { anyConstructed<EmprendimientoRepositoryRemote>().obtenerEmprendimientosAprobados() } throws RuntimeException("red")
        val vm = CatalogoViewModel(); advanceUntilIdle()
        assertTrue(vm.emprendimientos.value.isEmpty())
        assertTrue(vm.fotosEmprendimientos.value.isEmpty())
        assertFalse(vm.cargando.value)
        assertEquals("No se pudieron cargar los emprendimientos", vm.error.value)
    }
}
