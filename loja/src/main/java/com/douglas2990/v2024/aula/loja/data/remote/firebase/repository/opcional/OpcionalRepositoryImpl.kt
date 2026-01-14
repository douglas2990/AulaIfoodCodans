package com.douglas2990.v2024.aula.loja.data.remote.firebase.repository.opcional

import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.loja.domain.model.Opcional
import com.douglas2990.v2024.aula.core.util.ConstantesFirebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class OpcionalRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseFirestore: FirebaseFirestore
) : IOpcionalRepository {

    override suspend fun salvar(
        opcional: Opcional,
        uiStatus: (UIstatus<String>) -> Unit
    ) {
        try {

            val idLoja = firebaseAuth.currentUser?.uid ?:
            return uiStatus.invoke( UIstatus.Erro("Usuário não está logado") )

            val refOpcional = firebaseFirestore
                .collection( ConstantesFirebase.FIRESTORE_PRODUTOS )
                .document( idLoja )
                .collection( ConstantesFirebase.FIRESTORE_ITENS )
                .document( opcional.idProduto )
                .collection( ConstantesFirebase.FIRESTORE_OPCIONAIS )
                .document()

            val idOpcional = refOpcional.id
            opcional.id = idOpcional
            refOpcional.set( opcional ).await()

            uiStatus.invoke( UIstatus.Sucesso(idOpcional) )

        }catch (erroAtualizarCampo: Exception){
            uiStatus.invoke(UIstatus.Erro("Erro ao atualizar dados do Opcional"))
        }

    }

    override suspend fun listar(
        idProduto: String,
        uiStatus: (UIstatus<List<Opcional>>) -> Unit
    ) {
        try {

            val idLoja = firebaseAuth.currentUser?.uid ?:
            return uiStatus.invoke( UIstatus.Erro("Usuário não está logado") )

            val refOpcional = firebaseFirestore
                .collection( ConstantesFirebase.FIRESTORE_PRODUTOS )
                .document( idLoja )
                .collection( ConstantesFirebase.FIRESTORE_ITENS )
                .document( idProduto )
                .collection( ConstantesFirebase.FIRESTORE_OPCIONAIS )

            val querySnapshot = refOpcional.get().await()
            if( querySnapshot.documents.isNotEmpty() ){
                val listaOpcionais = querySnapshot.documents.mapNotNull { documentSnapshot ->
                    documentSnapshot.toObject( Opcional::class.java )
                }
                uiStatus.invoke(UIstatus.Sucesso( listaOpcionais ))
            }else{
                uiStatus.invoke(UIstatus.Sucesso(emptyList()))
            }
        }catch (erroRecuperarLoja: Exception){
            uiStatus.invoke(UIstatus.Erro("Erro ao recuperar produtos"))
        }
    }

    override suspend fun remover(
        opcional: Opcional,
        uiStatus: (UIstatus<Boolean>) -> Unit
    ) {
        try {

            val idLoja = firebaseAuth.currentUser?.uid ?:
            return uiStatus.invoke( UIstatus.Erro("Usuário não está logado") )

            val refOpcional = firebaseFirestore
                .collection( ConstantesFirebase.FIRESTORE_PRODUTOS )
                .document( idLoja )
                .collection( ConstantesFirebase.FIRESTORE_ITENS )
                .document( opcional.idProduto )
                .collection( ConstantesFirebase.FIRESTORE_OPCIONAIS )
                .document( opcional.id )

            refOpcional.delete().await()
            uiStatus.invoke( UIstatus.Sucesso( true ) )

        }catch ( erroAtualizarCampo: Exception ){
            uiStatus.invoke(UIstatus.Erro("Erro ao remover Opcional"))
        }

    }

}