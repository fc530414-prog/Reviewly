package com.example.reviewly.model

data class Resena(
    val id: Long = 0,
    val itemId: Long,
    val rating: Float,
    val comentario: String,
    val fechaModificacion: String = ""
)
