package com.example.appdevelopment

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<LoginActivity>()

    @Before
    fun setup() {
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun testRegisterClick_navigatesToRegistration() {
        composeRule.onNodeWithTag("register")
            .performClick()

        Intents.intended(hasComponent(RegistrationActivity::class.java.name))
    }

    @Test
    fun testInvalidEmail_showsErrorMessage() {
        composeRule.onNodeWithTag("email")
            .performTextInput("wrongemail")

        composeRule.onNodeWithTag("login")
            .performClick()

        composeRule.onNodeWithText("Enter a valid email address").assertIsDisplayed()
    }

    @Test
    fun testEmptyPassword_showsErrorMessage() {
        composeRule.onNodeWithTag("email")
            .performTextInput("test@gmail.com")

        composeRule.onNodeWithTag("login")
            .performClick()

        composeRule.onNodeWithText("Enter your password").assertIsDisplayed()
    }
}
