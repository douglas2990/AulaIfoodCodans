package com.douglas2990.v2024.aula.loja.data.remote.firebase.repository.produto

import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.loja.domain.model.Loja
import com.douglas2990.v2024.aula.loja.domain.model.Produto

interface IProdutoRepository {

    suspend fun salvar(
        produto: Produto,
        uIstatus: (UIstatus<String>) -> Unit
    )

    suspend fun atualizar(
        produto: Produto,
        uIstatus: (UIstatus<String>) -> Unit
    )

    suspend fun listar(
        uiStatus: (UIstatus<List<Produto>>) -> Unit
    )

    suspend fun recuperarProdutoPeloId(
        idProduto: String,
        uiStatus: (UIstatus<Produto>) -> Unit
    )

    suspend fun remover(
        idProduto: String,
        uiStatus: (UIstatus<Boolean>) -> Unit
    )
}