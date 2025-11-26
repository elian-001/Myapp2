package com.example.myapp2.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp2.model.News
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class HomeState {
    object Loading : HomeState()
    data class Success(val news: List<News>) : HomeState()
    data class Error(val message: String) : HomeState()
    object Idle : HomeState()
}

class HomeViewModel : ViewModel() {

    private val _homeState = MutableStateFlow<HomeState>(HomeState.Idle)
    val homeState = _homeState.asStateFlow()

    private val firestore = FirebaseFirestore.getInstance()

    init {
        getNews()
    }

    private fun getNews() {
        viewModelScope.launch {
            _homeState.value = HomeState.Loading
            try {
                val snapshot = firestore.collection("news")
                    .orderBy("date", Query.Direction.DESCENDING)
                    .get()
                    .await()
                val newsList = snapshot.documents.mapNotNull { document ->
                    document.toObject(News::class.java)?.copy(id = document.id)
                }
                _homeState.value = HomeState.Success(newsList)
            } catch (e: Exception) {
                _homeState.value = HomeState.Error(e.message ?: "Ocurrió un error inesperado")
            }
        }
    }

    fun logout() {
        FirebaseAuth.getInstance().signOut()
    }
}
