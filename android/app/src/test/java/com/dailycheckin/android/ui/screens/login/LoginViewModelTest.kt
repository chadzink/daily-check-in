package com.dailycheckin.android.ui.screens.login

import com.dailycheckin.android.BuildConfig
import com.dailycheckin.android.data.repository.AuthRepository
import com.dailycheckin.android.data.repository.AuthUser
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        authRepository = mockk(relaxed = true)
        viewModel = LoginViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `fillDemoCredentials populates demo email and password`() {
        viewModel.fillDemoCredentials()
        val state = viewModel.uiState.value
        assertEquals(BuildConfig.DEMO_EMAIL, state.email)
        assertEquals(BuildConfig.DEMO_PASSWORD, state.password)
        assertNull(state.errorMessage)
    }

    @Test
    fun `signIn with empty fields sets validation error without calling repository`() = runTest {
        viewModel.signIn()
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.errorMessage)
        coVerify(exactly = 0) { authRepository.signIn(any(), any()) }
    }

    @Test
    fun `signIn succeeds and clears error and submitting state`() = runTest {
        coEvery {
            authRepository.signIn(BuildConfig.DEMO_EMAIL, BuildConfig.DEMO_PASSWORD)
        } returns Result.success(AuthUser(uid = "user-1", email = BuildConfig.DEMO_EMAIL))

        viewModel.fillDemoCredentials()
        viewModel.signIn()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertNull(state.errorMessage)
        coVerify(exactly = 1) {
            authRepository.signIn(BuildConfig.DEMO_EMAIL, BuildConfig.DEMO_PASSWORD)
        }
    }

    @Test
    fun `signIn failure surfaces descriptive error message`() = runTest {
        coEvery {
            authRepository.signIn(any(), any())
        } returns Result.failure(IllegalArgumentException("Invalid password"))

        viewModel.onEmailChanged("dev@example.com")
        viewModel.onPasswordChanged("wrong")
        viewModel.signIn()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertEquals("Invalid password", state.errorMessage)
    }
}
