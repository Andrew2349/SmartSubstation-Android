
package com.example.smartsubstation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import com.example.smartsubstation.auth.AuthManager
import com.example.smartsubstation.auth.AuthScreen
import com.example.smartsubstation.ui.theme.SmartSubstationTheme

class AuthScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun authScreen_displaysLoginElements() {
        composeTestRule.setContent {
            SmartSubstationTheme {
                AuthScreen(
                    authManager = AuthManager(
                        ApplicationProvider
                            .getApplicationContext()
                    ),
                    onLoginSuccess = {}
                )
            }
        }

        composeTestRule.onNodeWithText("SmartSubstation").assertIsDisplayed()
        composeTestRule.onNodeWithText("Авторизація оператора").assertIsDisplayed()
        composeTestRule.onNodeWithText("Увійти").assertIsDisplayed()
    }

    @Test
    fun registrationButton_opensRegistrationScreen() {
        composeTestRule.setContent {
            SmartSubstationTheme {
                AuthScreen(
                    authManager = AuthManager(
                        ApplicationProvider
                            .getApplicationContext()
                    ),
                    onLoginSuccess = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Створити обліковий запис")
            .performClick()

        composeTestRule.onNodeWithText("Реєстрація оператора")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Повне ім'я")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Зареєструватися")
            .assertIsDisplayed()
    }

    @Test
    fun emptyLogin_displaysErrorMessage() {
        composeTestRule.setContent {
            SmartSubstationTheme {
                AuthScreen(
                    authManager = AuthManager(
                        ApplicationProvider
                            .getApplicationContext()
                    ),
                    onLoginSuccess = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Увійти").performClick()

        composeTestRule.onNodeWithText("Невірний логін або пароль")
            .assertIsDisplayed()
    }
}
