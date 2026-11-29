package com.example.fundaciontextil.viewmodel

import androidx.lifecycle.viewmodel.CreationExtras
import com.example.fundaciontextil.data.repository.AuthRepositoryRemote
import io.mockk.coEvery
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegistroEmprendedoraViewModelTest : SupabaseViewModelTest() {
    @Test fun actualizaciones_validaciones_guardado_factory_y_consumo() = runTest {
        coEvery { anyConstructed<AuthRepositoryRemote>().registrarEmprendedora(any(), any(), any(), any(), any(), any(), any(), any(), any()) } returns Unit
        val app = testApplication()
        val vm = RegistroEmprendedoraViewModel(app)
        vm.actualizarFoto("foto"); vm.actualizarRut("12345678-5"); vm.actualizarNombre("María")
        vm.actualizarRangoEtario("25 - 34"); vm.actualizarGenero("Femenino"); vm.actualizarNombreTaller("Taller")
        vm.actualizarDescripcion("x".repeat(301)); assertEquals("", vm.uiState.value.descripcion)
        vm.actualizarDescripcion("Textil circular")
        vm.actualizarRegion("Metropolitana de Santiago"); vm.actualizarComuna("Santiago")
        vm.alternarRubro("Tejido y bordado"); vm.alternarRubro("Reparación textil")
        vm.alternarRubro("Confección sostenible"); assertEquals(2, vm.uiState.value.rubros.size)
        vm.alternarRubro("Tejido y bordado"); assertEquals(1, vm.uiState.value.rubros.size)
        vm.actualizarWhatsapp("+56912345678"); vm.actualizarEmail("maria@example.com")
        vm.actualizarConsentimiento(true); vm.actualizarContrasenia("clave123"); vm.actualizarConfirmarContrasenia("clave123")
        vm.guardar(); advanceUntilIdle()
        assertTrue(vm.uiState.value.guardadoExitoso); assertFalse(vm.uiState.value.guardando)
        vm.consumirGuardado(); assertFalse(vm.uiState.value.guardadoExitoso)
        val factory = RegistroEmprendedoraViewModel.factory(app)
        assertNotNull(factory.create(RegistroEmprendedoraViewModel::class.java, CreationExtras.Empty))

        val invalido = RegistroEmprendedoraViewModel(app)
        invalido.guardar()
        assertNotNull(invalido.uiState.value.errorGeneral)
        with(invalido.uiState.value.errores) {
            assertNotNull(rut); assertNotNull(nombre); assertNotNull(rangoEtario); assertNotNull(genero)
            assertNotNull(nombreTaller); assertNotNull(descripcion); assertNotNull(region); assertNotNull(comuna)
            assertNotNull(rubros); assertNotNull(whatsapp); assertNotNull(email); assertNotNull(consentimiento)
            assertNotNull(contrasenia); assertNotNull(confirmarContrasenia)
        }
    }
}
