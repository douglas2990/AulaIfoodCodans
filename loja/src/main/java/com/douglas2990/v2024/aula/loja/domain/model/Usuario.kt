package com.douglas2990.v2024.aula.loja.domain.model

data class Usuario (
    val email: String,
    val senha: String,
    val nome: String = "",
    val telefone: String = "",
)