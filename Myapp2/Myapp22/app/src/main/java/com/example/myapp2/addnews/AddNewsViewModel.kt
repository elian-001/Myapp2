package com.example.myapp2.addnews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp2.model.News
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class AddNewsState {
    object Loading : AddNewsState()
    object Success : AddNewsState()
    data class Error(val message: String) : AddNewsState()
    object Idle : AddNewsState()
}

class AddNewsViewModel : ViewModel() {

    private val _addNewsState = MutableStateFlow<AddNewsState>(AddNewsState.Idle)
    val addNewsState = _addNewsState.asStateFlow()

    fun addNews(title: String, summary: String, content: String, author: String, imageUrl: String) {
        viewModelScope.launch {
            _addNewsState.value = AddNewsState.Loading
            if (title.isEmpty() || summary.isEmpty() || content.isEmpty() || author.isEmpty()) {
                _addNewsState.value = AddNewsState.Error("Todos los campos son obligatorios.")
                return@launch
            }
            try {
                val newNews = News(
                    title = title,
                    summary = summary,
                    content = content,
                    author = author,
                    date = Timestamp.now(),
                    imageUrl = imageUrl
                )
                FirebaseFirestore.getInstance().collection("news").add(newNews).await()
                _addNewsState.value = AddNewsState.Success
            } catch (e: Exception) {
                _addNewsState.value = AddNewsState.Error(e.message ?: "Ocurrió un error inesperado")
            }
        }
    }
}
