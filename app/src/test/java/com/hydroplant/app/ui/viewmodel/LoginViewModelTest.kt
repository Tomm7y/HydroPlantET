package com.hydroplant.app.ui.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.hydroplant.app.data.model.LoginRequest
import com.hydroplant.app.data.model.RegisterRequest
import com.hydroplant.app.data.model.UserResponse
import com.hydroplant.app.data.remote.HydroApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations

@ExperimentalCoroutinesApi
class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = UnconfinedTestDispatcher()

    @Mock lateinit var api: HydroApiService
    @Mock lateinit var loginObserver: Observer<Result<UserResponse>>
    @Mock lateinit var errorObserver: Observer<String>

    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        viewModel = LoginViewModel(api)

        viewModel.loginResult.observeForever(loginObserver)
        viewModel.validationError.observeForever(errorObserver)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login con credenciales validas retorna exito`() = runTest {
        // GIVEN (DADO)
        val user = "testUser"
        val pass = "password123"
        val mockResponse = UserResponse(1, user, "BASICO")
        val request = LoginRequest(user, pass)

        // Solución: Usar el objeto específico 'request' en lugar de any() para evitar NPE
        `when`(api.login(request)).thenReturn(mockResponse)

        // WHEN (CUANDO)
        viewModel.login(user, pass)

        // THEN (ENTONCES)
        verify(loginObserver).onChanged(Result.success(mockResponse))
    }

    @Test
    fun `login con error de red retorna fallo`() = runTest {
        // GIVEN
        val user = "user"
        val pass = "pass"
        val request = LoginRequest(user, pass)

        `when`(api.login(request)).thenThrow(RuntimeException("Error de red"))

        // WHEN
        viewModel.login(user, pass)

        // THEN
        // Solución: En lugar de usar captors (que dan problemas con Result en Kotlin),
        // verificamos directamente el valor actual del LiveData.
        val resultadoActual = viewModel.loginResult.value

        assertNotNull("El resultado no debería ser nulo", resultadoActual)
        assertTrue("El resultado debería ser un fallo", resultadoActual!!.isFailure)
    }

    @Test
    fun `registro con contraseña corta genera error de validacion`() = runTest {
        // WHEN (Contraseña de 3 caracteres)
        viewModel.register("nuevoUser", "123")

        // THEN
        verify(errorObserver).onChanged("La contraseña debe tener mínimo 8 caracteres")

        // Verificamos que NO se llamó a la API.
        verifyNoInteractions(api)
    }

    @Test
    fun `registro sin numeros genera error de validacion`() = runTest {
        // WHEN (Contraseña larga pero sin números)
        viewModel.register("nuevoUser", "passwordlarga")

        // THEN
        verify(errorObserver).onChanged("La contraseña debe incluir al menos un número")
        verifyNoInteractions(api)
    }
}