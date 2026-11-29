package com.example.fundaciontextil.viewmodel

import com.example.fundaciontextil.data.repository.AuthRepositoryRemote
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class LoginViewModelTest : SupabaseViewModelTest() {
    @Test fun estado_validacion_login_y_consumo() = runTest {
        coEvery { anyConstructed<AuthRepositoryRemote>().iniciarSesionConRol(any(), any(), "emprendedora") } returns Unit
        val vm = LoginViewModel(testApplication())
        assertEquals("", vm.email.value); assertEquals("", vm.contrasenia.value)
        assertFalse(vm.cargando.value); assertFalse(vm.loginExitoso.value)
        vm.iniciarSesion(); assertNotNull(vm.error.value)
        vm.actualizarEmail("maria@example.com"); vm.actualizarContrasenia("clave")
        assertEquals("maria@example.com", vm.email.value); assertEquals("clave", vm.contrasenia.value)
        assertNull(vm.error.value)
        vm.iniciarSesion(); advanceUntilIdle()
        assertTrue(vm.loginExitoso.value); assertFalse(vm.cargando.value)
        vm.consumirLogin(); assertFalse(vm.loginExitoso.value)
        coVerify { anyConstructed<AuthRepositoryRemote>().iniciarSesionConRol("maria@example.com", "clave", "emprendedora") }
    }
}
