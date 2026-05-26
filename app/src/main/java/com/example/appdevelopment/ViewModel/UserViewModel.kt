package com.example.appdevelopment.ViewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.appdevelopment.repo.UserRepoImpl
import com.example.c38.model.UserModel

class UserViewModel : ViewModel() {

    private val repo = UserRepoImpl()

    private val _loading = MutableLiveData<Boolean>()
    val loading: MutableLiveData<Boolean> get() = _loading

    private val _user = MutableLiveData<UserModel?>()
    val user: MutableLiveData<UserModel?> get() = _user

    private val _allUsers = MutableLiveData<List<UserModel?>>()
    val allUsers: MutableLiveData<List<UserModel?>> get() = _allUsers

    fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
        repo.login(email, password, callback)
    }

    fun forgetPassword(email: String, callback: (Boolean, String) -> Unit) {
        repo.forgetPassword(email, callback)
    }

    fun getUserById(id: String) {
        _loading.value = true
        repo.getUserById(id) { success, msg, data ->
            if (success) {
                _user.value = data
            } else {
                _user.value = null
            }
            _loading.value = false
        }
    }

    fun getAllUser() {
        _loading.value = true
        repo.getAllUser { success, message, data ->
            if (success) {
                _allUsers.value = data
            } else {
                _allUsers.value = emptyList()
            }
            _loading.value = false
        }
    }

    fun register(email: String, password: String, callback: (Boolean, String, String) -> Unit) {
        repo.register(email, password, callback)
    }

    fun addUser(id: String, userModel: UserModel, callback: (Boolean, String) -> Unit) {
        repo.addUser(id, userModel, callback)
    }

    fun editProfile(id: String, userModel: UserModel, callback: (Boolean, String) -> Unit) {
        repo.editProfile(id, userModel, callback)
    }

    fun deleteUser(id: String, callback: (Boolean, String) -> Unit) {
        repo.deleteUser(id, callback)
    }

    fun logout(callback: (Boolean, String) -> Unit) {
        repo.logout(callback)
    }
}