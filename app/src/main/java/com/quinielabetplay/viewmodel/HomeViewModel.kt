package com.quinielabetplay.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quinielabetplay.data.model.PartidoDTO
import com.quinielabetplay.data.repository.PartidosRepository
import com.quinielabetplay.data.repository.VotosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val repo = PartidosRepository()
    private val votosRepo = VotosRepository()

    private val _proximosPartidos = MutableStateFlow<List<PartidoDTO>>(emptyList())
    val proximosPartidos: StateFlow<List<PartidoDTO>> = _proximosPartidos.asStateFlow()

    private val _ultimosResultados = MutableStateFlow<List<PartidoDTO>>(emptyList())
    val ultimosResultados: StateFlow<List<PartidoDTO>> = _ultimosResultados.asStateFlow()

    private val _misVotos = MutableStateFlow<Map<String, String>>(emptyMap())
    val misVotos: StateFlow<Map<String, String>> = _misVotos.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _mostrarResultados = MutableStateFlow(false)
    val mostrarResultados: StateFlow<Boolean> = _mostrarResultados.asStateFlow()

    init {
        cargarDatos()
        observarVotos()
    }

    fun cargarDatos(forzar: Boolean = false) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            // Cargar próximos partidos
            val resultadoProximos = repo.getProximosPartidos(forzar)
            resultadoProximos.onSuccess { partidos ->
                _proximosPartidos.value = partidos
            }.onFailure { e ->
                _error.value = "No se pudieron cargar los partidos. Revisa tu conexión."
            }

            // Cargar últimos resultados
            val resultadoResultados = repo.getUltimosResultados(forzar)
            resultadoResultados.onSuccess { partidos ->
                _ultimosResultados.value = partidos
            }

            _isLoading.value = false
        }
    }

    private fun observarVotos() {
        viewModelScope.launch {
            votosRepo.getVotosUsuario().collect { votos ->
                _misVotos.value = votos
            }
        }
    }

    fun votar(idEvent: String, prediccion: String, equipoLocal: String, equipoVisitante: String) {
        viewModelScope.launch {
            votosRepo.votar(idEvent, prediccion, equipoLocal, equipoVisitante)
        }
    }

    fun toggleVista() {
        _mostrarResultados.value = !_mostrarResultados.value
    }

    fun refresh() {
        cargarDatos(forzar = true)
    }

    fun limpiarError() {
        _error.value = null
    }
}
