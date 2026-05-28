package com.quinielabetplay.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.quinielabetplay.data.model.RankingItem
import com.quinielabetplay.data.repository.VotosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RankingViewModel : ViewModel() {
    private val votosRepo = VotosRepository()

    private val _ranking = MutableStateFlow<List<RankingItem>>(emptyList())
    val ranking: StateFlow<List<RankingItem>> = _ranking.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val userId: String = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    init {
        cargarRanking()
    }

    fun cargarRanking() {
        viewModelScope.launch {
            _isLoading.value = true
            votosRepo.getRanking().collect { lista ->
                _ranking.value = lista
                _isLoading.value = false
            }
        }
    }
}
