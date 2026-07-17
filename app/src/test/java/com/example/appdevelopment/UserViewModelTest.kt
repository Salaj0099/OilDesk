package com.example.appdevelopment

import com.example.appdevelopment.repo.UserRepo
import com.example.appdevelopment.viewmodel.UserViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class UserViewModelTest {

    @Test
    fun login_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "Login successful")
            null
        }.`when`(repo).login(eq("test@gmail.com"), eq("123456"), any())

        var successResult = false
        var messageResult = ""

        viewModel.login("test@gmail.com", "123456") { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Login successful", messageResult)

        verify(repo).login(eq("test@gmail.com"), eq("123456"), any())
    }

    @Test
    fun login_failure_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "Invalid email or password. Please try again or sign up first.")
            null
        }.`when`(repo).login(eq("wrong@gmail.com"), eq("badpass"), any())

        var successResult = true
        var messageResult = ""

        viewModel.login("wrong@gmail.com", "badpass") { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertFalse(successResult)
        assertEquals("Invalid email or password. Please try again or sign up first.", messageResult)

        verify(repo).login(eq("wrong@gmail.com"), eq("badpass"), any())
    }

    @Test
    fun logout_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(0)
            callback(true, "Logout successful")
            null
        }.`when`(repo).logout(any())

        var successResult = false

        viewModel.logout { success, _ ->
            successResult = success
        }

        assertTrue(successResult)
        verify(repo).logout(any())
    }
}
