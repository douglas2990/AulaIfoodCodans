package com.douglas2990.v2024.aula.aulaifood.domain.model

data class PedidoHistorico(
    val data: String = "",
    val nomeLoja: String = "",
    val urlLoja: String = "",
    val itens: List<String> = listOf(),
)

