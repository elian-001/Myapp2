package com.example.myapp2.recoverpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

sealed class RecoverState {
    object Loading : RecoverState()
    data class Success(val newPassword: String) : RecoverState()
    data class Error(val message: String) : RecoverState()
    object Idle : RecoverState()
}

class RecoverPasswordViewModel : ViewModel() {

    private val _recoverState = MutableStateFlow<RecoverState>(RecoverState.Idle)
    val recoverState = _recoverState.asStateFlow()

    fun recoverPassword(email: String) {
        viewModelScope.launch {
            _recoverState.value = RecoverState.Loading
            if (email.isEmpty()) {
                _recoverState.value = RecoverState.Error("El correo no puede estar vacío.")
                return@launch
            }
            try {
                val methods = FirebaseAuth.getInstance().fetchSignInMethodsForEmail(email).await()
                if (methods.signInMethods.isNullOrEmpty()) {
                    _recoverState.value = RecoverState.Error("El correo electrónico no está registrado.")
                } else {
                    // Generamos una contraseña aleatoria como se solicita, pero no la actualizamos en Firebase.
                    val newPassword = UUID.randomUUID().toString().substring(0, 8)
                    _recoverState.value = RecoverState.Success(newPassword)
                }
            } catch (e: Exception) {
                _recoverState.value = RecoverState.Error(e.message ?: "Ocurrió un error inesperado")
            }
        }
    }

    fun resetState() {
        _recoverState.value = RecoverState.Idle
    }
}
