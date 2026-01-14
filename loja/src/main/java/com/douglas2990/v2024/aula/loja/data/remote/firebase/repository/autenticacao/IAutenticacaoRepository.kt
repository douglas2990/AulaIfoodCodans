package com.douglas2990.v2024.aula.loja.data.remote.firebase.repository.autenticacao

import com.douglas2990.v2024.aula.loja.domain.model.Usuario
import com.douglas2990.v2024.aula.core.UIstatus

interface IAutenticacaoRepository {

    suspend fun cadastrarUsuario(
        usuario: Usuario,
        uIstatus: (UIstatus<Boolean>) -> Unit
    )
    suspend fun logarUsuario(
        usuario: Usuario, uIstatus: (UIstatus<Boolean>)->Unit
    )
    fun verificarUsuarioLogado() : Boolean
}