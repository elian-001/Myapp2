package com.example.myapp2.model

import com.google.firebase.Timestamp

data class News(
    val id: String = "",
    val title: String = "",
    val summary: String = "",
    val content: String = "",
    val author: String = "",
    val date: Timestamp = Timestamp.now(),
    val imageUrl: String = ""
)
