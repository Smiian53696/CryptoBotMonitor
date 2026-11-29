package com.example.cryptobotmonitor.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cryptobotmonitor.data.auth.AuthRepositoryInterface
import com.example.cryptobotmonitor.presentation.auth.AuthViewModel
import com.example.cryptobotmonitor.presentation.auth.LoginScreen
import com.example.cryptobotmonitor.presentation.auth.RegisterScreen
import com.example.cryptobotmonitor.ui.theme.CryptoBotMonitorTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // Repozytorium testowe bez połączenia z Firebase
    private val repository = object : AuthRepositoryInterface {

        override fun login(
            email: String,
            password: String,
            onResult: (Boolean, String?) -> Unit
        ) {
            onResult(true, null)
        }

        override fun register(
            email: String,
            password: String,
            onResult: (Boolean, String?) -> Unit
        ) {
            onResult(true, null)
        }
    }

    private fun showLoginScreen(
        viewModel: AuthViewModel,
        onRegisterClick: () -> Unit = {}
    ) {
        composeTestRule.setContent {
            CryptoBotMonitorTheme {
                LoginScreen(
                    onLoginSuccess = {},
                    onRegisterClick = onRegisterClick,
                    viewModel = viewModel
                )
            }
        }
    }

    // Sprawdzenie elementów ekranu logowania
    @Test
    fun loginScreen_isDisplayed() {
        showLoginScreen(AuthViewModel(repository))

        composeTestRule
            .onNodeWithText("Witaj ponownie!")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Zaloguj się")
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Zarejestruj się")
            .performScrollTo()
            .assertIsDisplayed()
    }

    // Sprawdzenie wprowadzania danych
    @Test
    fun loginScreen_enterCredentials() {
        val viewModel = AuthViewModel(repository)

        showLoginScreen(viewModel)

        val fields = composeTestRule
            .onAllNodes(hasSetTextAction())

        fields.assertCountEquals(2)

        fields[0].performTextInput("test@example.com")
        fields[1].performTextInput("Password123")

        composeTestRule.runOnIdle {
            assertEquals(
                "test@example.com",
                viewModel.uiState.value.email
            )

            assertEquals(
                "Password123",
                viewModel.uiState.value.password
            )
        }
    }

    // Sprawdzenie kliknięcia przycisku rejestracji
    @Test
    fun loginScreen_registerButtonClick() {
        var registerClicked = false

        showLoginScreen(
            viewModel = AuthViewModel(repository),
            onRegisterClick = {
                registerClicked = true
            }
        )

        composeTestRule
            .onNodeWithText("Zarejestruj się")
            .performScrollTo()
            .performClick()

        composeTestRule.runOnIdle {
            assertTrue(registerClicked)
        }
    }

    // Sprawdzenie ekranu rejestracji
    @Test
    fun registerScreen_isDisplayed() {
        composeTestRule.setContent {
            CryptoBotMonitorTheme {
                RegisterScreen(
                    onRegisterSuccess = {},
                    onLoginClick = {},
                    viewModel = AuthViewModel(repository)
                )
            }
        }

        composeTestRule
            .onNodeWithText("Utwórz konto")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Zarejestruj się")
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule
            .onAllNodes(hasSetTextAction())
            .assertCountEquals(2)
    }
}
