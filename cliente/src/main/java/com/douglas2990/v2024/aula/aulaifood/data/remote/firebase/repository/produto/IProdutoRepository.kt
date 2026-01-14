package com.douglas2990.v2024.aula.aulaifood.data.remote.firebase.repository.produto

import com.douglas2990.v2024.aula.aulaifood.domain.model.Opcional
import com.douglas2990.v2024.aula.aulaifood.domain.model.Produto
import com.douglas2990.v2024.aula.core.UIstatus


interface IProdutoRepository {

    suspend fun listar(
        idLoja: String,
        uiStatus: (UIstatus<List<Produto>>) -> Unit
    )

    suspend fun recuperarProdutoPeloId(
        idLoja: String,
        idProduto: String,
        uiStatus: (UIstatus<Produto>) -> Unit
    )

    suspend fun listarOpcionais(
        idLoja: String,
        idProduto: String,
        uiStatus: (UIstatus<List<Opcional>>) -> Unit
    )


}