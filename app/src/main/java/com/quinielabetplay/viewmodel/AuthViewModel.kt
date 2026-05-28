package com.quinielabetplay.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Responsabilidad: Gestionar el estado de la autenticación de la aplicación conectándose a Firebase Auth.

sealed interface AuthUiState {
    object Loading : AuthUiState
    data class LoggedIn(val user: FirebaseUser) : AuthUiState
    object LoggedOut : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Loading)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkAuthState()
    }

    /**
     * Verifica si ya hay una sesión activa con Firebase Auth al abrir la aplicación.
     */
    fun checkAuthState() {
        _uiState.value = AuthUiState.Loading
        val currentUser = auth.currentUser
        if (currentUser != null) {
            _uiState.value = AuthUiState.LoggedIn(currentUser)
        } else {
            _uiState.value = AuthUiState.LoggedOut
        }
    }

    /**
     * Inicia sesión con Firebase utilizando el ID Token obtenido del flujo de Google Sign-In.
     */
    fun signInWithGoogle(idToken: String) {
        _uiState.value = AuthUiState.Loading
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        _uiState.value = AuthUiState.LoggedIn(user)
                    } else {
                        _uiState.value = AuthUiState.Error("Error: No se pudo obtener la información de usuario de Firebase.")
                    }
                } else {
                    val errorMessage = task.exception?.localizedMessage ?: "Error de conexión con Firebase Auth."
                    _uiState.value = AuthUiState.Error(errorMessage)
                }
            }
    }

    /**
     * Cierra la sesión del usuario actual tanto en Firebase como localmente.
     */
    fun signOut() {
        _uiState.value = AuthUiState.Loading
        auth.signOut()
        _uiState.value = AuthUiState.LoggedOut
    }
}
