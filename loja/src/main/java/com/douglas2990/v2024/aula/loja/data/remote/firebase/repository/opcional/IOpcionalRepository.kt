package com.douglas2990.v2024.aula.loja.data.remote.firebase.repository.opcional

import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.loja.domain.model.Opcional

interface IOpcionalRepository {

    suspend fun salvar(
        opcional: Opcional,
        uiStatus: (UIstatus<String>) -> Unit
    )

    suspend fun listar(
        idProduto: String,
        uiStatus: (UIstatus<List<Opcional>>) -> Unit
    )

    suspend fun remover(
        opcional: Opcional,
        uiStatus: (UIstatus<Boolean>) -> Unit
    )

}