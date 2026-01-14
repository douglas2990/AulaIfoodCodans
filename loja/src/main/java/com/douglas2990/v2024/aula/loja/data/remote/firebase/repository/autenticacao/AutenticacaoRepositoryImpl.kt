package com.douglas2990.v2024.aula.loja.data.remote.firebase.repository.autenticacao

import com.douglas2990.v2024.aula.loja.domain.model.Usuario
import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.loja.domain.model.Loja
import com.douglas2990.v2024.aula.core.util.ConstantesFirebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AutenticacaoRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseFirestore: FirebaseFirestore
): IAutenticacaoRepository {
    override suspend fun cadastrarUsuario(
        usuario: Usuario,
        uIstatus: (UIstatus<Boolean>)->Unit
        ){

        try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(
                usuario.email, usuario.senha
            ).await()

            //Salvar Firestore -> Loja
            val idLoja = authResult.user?.uid ?:
                return uIstatus.invoke( UIstatus.Erro("Usuário não esta logado") )

            val loja = Loja(
                idLoja = idLoja, nome = usuario.nome, telefone = usuario.telefone
            )

            val refLoja = firebaseFirestore
                .collection(ConstantesFirebase.FIRESTORE_LOJAS)
                .document( idLoja )

            refLoja.set( loja ).await()

            uIstatus.invoke(
                UIstatus.Sucesso( true )
            )

        }catch ( erroUsuarioJaCadastrado: FirebaseAuthUserCollisionException ){
            uIstatus.invoke(
                UIstatus.Erro("Usuario ja cadastrado!")
            )
        }catch ( erroEmailInvalido: FirebaseAuthInvalidCredentialsException ){
            uIstatus.invoke(
                UIstatus.Erro("Email está inválido, digite outro email!")
            )
        }catch ( erroSenhaFraca: FirebaseAuthWeakPasswordException ){
            uIstatus.invoke(
                UIstatus.Erro("Sua senha esta muito fraca, digite mais caracteres!")
            )
        }catch ( erroPadrao: Exception ){
            uIstatus.invoke(
                UIstatus.Erro("Erro ao fazer seu cadastro, tente novamente!")
            )
        }
    }

    override suspend fun logarUsuario(
        usuario: Usuario,
        uIstatus: (UIstatus<Boolean>)->Unit
    ) {

        try {
            val retorno = firebaseAuth.signInWithEmailAndPassword(
                usuario.email, usuario.senha
            ).await() != null

            if ( retorno ){
                uIstatus.invoke(
                    UIstatus.Sucesso( true )
                )
            }

        }catch ( erroUsuarioInvalido: FirebaseAuthInvalidUserException ){
            uIstatus.invoke(
                UIstatus.Erro("Email inválido, usuário não cadastrado!")
            )
        }catch ( erroSenhaInvalida: FirebaseAuthInvalidCredentialsException ){
            uIstatus.invoke(
                UIstatus.Erro("A senha digitada está errada")
            )
        }catch ( erroPadrao: Exception ){
            uIstatus.invoke(
                UIstatus.Erro("Dados de acesso errados, tente novamente!")
            )
        }


    }

    override fun verificarUsuarioLogado(): Boolean {
        return firebaseAuth.currentUser != null
    }
}