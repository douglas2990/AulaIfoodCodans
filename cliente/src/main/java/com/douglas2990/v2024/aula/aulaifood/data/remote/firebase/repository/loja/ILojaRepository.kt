package com.douglas2990.v2024.aula.aulaifood.data.remote.firebase.repository.loja

import com.douglas2990.v2024.aula.aulaifood.domain.model.Loja
import com.douglas2990.v2024.aula.core.UIstatus


interface ILojaRepository {


    suspend fun recuperarDadosLoja(
        idLoja: String,
        uIstatus: (UIstatus<Loja>)->Unit)

    suspend fun listar(
        uIstatus: (UIstatus<List<Loja>>)->Unit)

}