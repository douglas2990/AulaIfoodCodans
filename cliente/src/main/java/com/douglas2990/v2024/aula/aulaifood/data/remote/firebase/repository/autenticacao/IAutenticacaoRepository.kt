package com.douglas2990.v2024.aula.aulaifood.data.remote.firebase.repository.autenticacao

import com.douglas2990.v2024.aula.aulaifood.domain.model.Usuario
import com.douglas2990.v2024.aula.core.UIstatus

interface IAutenticacaoRepository {
    suspend fun cadastrarUsuario(
        usuario: Usuario,
        uiStatus: (UIstatus<Boolean>)->Unit
    )
    suspend fun logarUsuario(
        usuario: Usuario,
        uiStatus: (UIstatus<Boolean>)->Unit
    )

    suspend fun atualizarUsuario(
        usuario: Usuario,
        uiStatus: (UIstatus<String>) -> Unit
    )

    suspend fun recuperarDadosUsuarioLogado(
        uiStatus: (UIstatus<Usuario>) -> Unit
    )

    fun verificarUsuarioLogado() : Boolean
    fun recuperarIdUsuarioLogado(): String
    fun deslogarUsuario()
}