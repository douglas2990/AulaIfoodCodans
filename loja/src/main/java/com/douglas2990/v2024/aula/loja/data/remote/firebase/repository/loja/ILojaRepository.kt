package com.douglas2990.v2024.aula.loja.data.remote.firebase.repository.loja

import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.loja.domain.model.Categoria
import com.douglas2990.v2024.aula.loja.domain.model.Loja

interface ILojaRepository {
    suspend fun atualizarCampo(
        campo: Map<String, Any>,//mapof("categoria" to  )
        uIstatus: (UIstatus<Boolean>)->Unit
        )

    suspend fun recuperarDadosLoja(
        uIstatus: (UIstatus<Loja>)->Unit)

    suspend fun recuperarCategorias(
        uIstatus: (UIstatus<List<Categoria>>
                )->Unit)
    suspend fun atualizarLoja(
        loja: Loja,
        uIstatus: (UIstatus<Boolean>) -> Unit
    )
}