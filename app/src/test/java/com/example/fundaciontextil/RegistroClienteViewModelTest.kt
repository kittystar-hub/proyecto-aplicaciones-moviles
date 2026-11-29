package com.example.fundaciontextil.viewmodel

import com.example.fundaciontextil.data.model.ClienteRemote
import com.example.fundaciontextil.data.repository.AuthRepositoryRemote
import io.mockk.coEvery
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class RegistroClienteViewModelTest : SupabaseViewModelTest() {
    @Test fun setters_validacion_y_registro_exitoso() = runTest {
        coEvery { anyConstructed<AuthRepositoryRemote>().registrarCliente(any(), any(), any()) } returns Unit
        val vm = RegistroClienteViewModel(testApplication())
        vm.actualizarNombre(" Ana "); vm.actualizarApellido(" Pérez "); vm.actualizarEmail(" ANA@EXAMPLE.COM ")
        vm.actualizarContrasenia("clave123"); vm.actualizarConfirmarContrasenia("clave123")
        vm.actualizarTelefono("+56912345678"); vm.actualizarFoto("content://foto")
        with(vm.uiState.value) {
            assertEquals(" Ana ", nombre); assertEquals(" Pérez ", apellido)
            assertEquals(" ANA@EXAMPLE.COM ", email); assertEquals("clave123", contrasenia)
            assertEquals("clave123", confirmarContrasenia); assertEquals("+56912345678", telefono)
            assertEquals("content://foto", fotoUri)
        }
        vm.guardar(); advanceUntilIdle()
        assertTrue(vm.uiState.value.guardadoExitoso)
        assertEquals("Tu cuenta fue creada. Revisa tu correo electrónico para confirmar tu dirección antes de iniciar sesión.", vm.uiState.value.mensajeExito)
        assertFalse(vm.uiState.value.guardando)

        val invalido = RegistroClienteViewModel(testApplication())
        invalido.guardar()
        with(invalido.uiState.value) {
            assertEquals("El nombre es obligatorio", nombreError)
            assertEquals("El apellido es obligatorio", apellidoError)
            assertEquals("El correo es obligatorio", emailError)
            assertEquals("La contraseña es obligatoria", contraseniaError)
            assertEquals("Debes confirmar la contraseña", confirmarContraseniaError)
            assertNull(telefonoError)
        }
    }
}
