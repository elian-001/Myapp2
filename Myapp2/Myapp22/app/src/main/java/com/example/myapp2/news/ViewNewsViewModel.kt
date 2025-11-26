package com.example.myapp2.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp2.model.News
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class ViewNewsState {
    object Loading : ViewNewsState()
    data class Success(val news: News) : ViewNewsState()
    data class Error(val message: String) : ViewNewsState()
    object Idle : ViewNewsState()
}

class ViewNewsViewModel : ViewModel() {

    private val _viewNewsState = MutableStateFlow<ViewNewsState>(ViewNewsState.Idle)
    val viewNewsState = _viewNewsState.asStateFlow()

    private val firestore = FirebaseFirestore.getInstance()

    fun getNewsById(newsId: String) {
        viewModelScope.launch {
            _viewNewsState.value = ViewNewsState.Loading
            if (newsId.isEmpty()) {
                _viewNewsState.value = ViewNewsState.Error("No se ha proporcionado un ID de noticia.")
                return@launch
            }
            try {
                val document = firestore.collection("news").document(newsId).get().await()
                val news = document.toObject(News::class.java)
                if (news != null) {
                    _viewNewsState.value = ViewNewsState.Success(news.copy(id = document.id))
                } else {
                    _viewNewsState.value = ViewNewsState.Error("No se encontró la noticia.")
                }
            } catch (e: Exception) {
                _viewNewsState.value = ViewNewsState.Error(e.message ?: "Ocurrió un error inesperado")
            }
        }
    }

    fun clearError() {
        _viewNewsState.value = ViewNewsState.Idle
    }
}
