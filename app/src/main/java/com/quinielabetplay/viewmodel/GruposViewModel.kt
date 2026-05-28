package com.quinielabetplay.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.quinielabetplay.data.model.Grupo
import com.quinielabetplay.data.repository.GruposRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Responsabilidad: Gestión del estado de grupos de amigos — crear, unirse, listar y abandonar.
class GruposViewModel : ViewModel() {

    private val repo = GruposRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _misGrupos = MutableStateFlow<List<Grupo>>(emptyList())
    val misGrupos: StateFlow<List<Grupo>> = _misGrupos.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Mensaje de éxito (contiene el código del grupo recién creado)
    private val _mensajeExito = MutableStateFlow<String?>(null)
    val mensajeExito: StateFlow<String?> = _mensajeExito.asStateFlow()

    // Código del grupo recién creado para mostrarlo en el diálogo
    private val _codigoCreado = MutableStateFlow<String?>(null)
    val codigoCreado: StateFlow<String?> = _codigoCreado.asStateFlow()

    init {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            observarMisGrupos(userId)
        }
    }

    private fun observarMisGrupos(userId: String) {
        viewModelScope.launch {
            repo.getMisGrupos(userId).collect { grupos ->
                _misGrupos.value = grupos
            }
        }
    }

    fun crearGrupo(nombre: String) {
        if (nombre.isBlank()) {
            _error.value = "El nombre del grupo no puede estar vacío"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = repo.crearGrupo(nombre)
            result.onSuccess { grupo ->
                _codigoCreado.value = grupo.codigo
                _mensajeExito.value = "¡Grupo '${grupo.nombre}' creado! Código: ${grupo.codigo}"
            }.onFailure { e ->
                _error.value = e.message ?: "Error al crear el grupo"
            }
            _isLoading.value = false
        }
    }

    fun unirseAGrupo(codigo: String) {
        if (codigo.length != 6) {
            _error.value = "El código debe tener 6 caracteres"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = repo.unirseAGrupo(codigo)
            result.onSuccess { grupo ->
                _mensajeExito.value = "¡Te uniste a '${grupo.nombre}'! 🎉"
            }.onFailure { e ->
                _error.value = e.message ?: "Código inválido o grupo no encontrado"
            }
            _isLoading.value = false
        }
    }

    fun abandonarGrupo(grupoId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repo.abandonarGrupo(grupoId)
            result.onFailure { e ->
                _error.value = e.message ?: "Error al abandonar el grupo"
            }
            _isLoading.value = false
        }
    }

    fun limpiarMensaje() {
        _mensajeExito.value = null
        _error.value = null
        _codigoCreado.value = null
    }
}
