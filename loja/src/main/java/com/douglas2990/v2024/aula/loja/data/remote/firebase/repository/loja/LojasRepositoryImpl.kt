package com.douglas2990.v2024.aula.loja.data.remote.firebase.repository.loja

import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.loja.domain.model.Categoria
import com.douglas2990.v2024.aula.loja.domain.model.Loja
import com.douglas2990.v2024.aula.core.util.ConstantesFirebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class LojasRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseFirestore: FirebaseFirestore
): ILojaRepository {

    override suspend fun atualizarLoja(
        loja: Loja,
        uiStatus: (UIstatus<Boolean>) -> Unit
    ) {
        try {

            val idLoja = firebaseAuth.currentUser?.uid ?:
            return uiStatus.invoke( UIstatus.Erro("Usuário não está logado") )

            val refLoja = firebaseFirestore
                .collection(ConstantesFirebase.FIRESTORE_LOJAS)
                .document( idLoja )
            refLoja.update( loja.toMap() ).await()

            uiStatus.invoke(UIstatus.Sucesso(true))

        }catch (erroAtualizarCampo: Exception){
            uiStatus.invoke(UIstatus.Erro("Erro ao atualizar dados da loja"))
        }

    }

    override suspend fun atualizarCampo(
        campo: Map<String, Any>,
        uIstatus: (UIstatus<Boolean>) -> Unit
    ) {

        try {

            val idLoja = firebaseAuth.currentUser?.uid ?:
                return uIstatus.invoke( UIstatus.Erro("Usuário não esta logado") )

            val refLoja = firebaseFirestore
                .collection(ConstantesFirebase.FIRESTORE_LOJAS)
                .document( idLoja )

            refLoja.update( campo ).await()

            uIstatus.invoke(UIstatus.Sucesso(true))


        }catch (erroAtualizarCampo: Exception) {
            uIstatus.invoke(UIstatus.Erro("Erro ao atualizar dados"))
        }
    }

    override suspend fun recuperarDadosLoja(uIstatus: (UIstatus<Loja>) -> Unit) {
        try {

            val idLoja = firebaseAuth.currentUser?.uid ?:
            return uIstatus.invoke( UIstatus.Erro("Usuário não esta logado") )

            val refLoja = firebaseFirestore
                .collection(ConstantesFirebase.FIRESTORE_LOJAS)
                .document( idLoja )

            val documentSnapshot = refLoja.get().await()
            if( documentSnapshot.exists() ){
                val loja = documentSnapshot.toObject( Loja::class.java )
                if (loja != null){
                    uIstatus.invoke(UIstatus.Sucesso(loja))
                }else {
                    uIstatus.invoke(UIstatus.Erro("Erro ao converter dados da loja"))
                }
            }else{
                uIstatus.invoke(UIstatus.Erro("Não existem dados para a loja"))
            }

        }catch (erroRecuperarLoja: Exception){
            uIstatus.invoke(UIstatus.Erro("Erro ao recuperar dados da loja"))
        }
    }

    override suspend fun recuperarCategorias(
        uiStatus: (UIstatus<List<Categoria>>) -> Unit
    ) {
        try {

            val refCategorias = firebaseFirestore
                .collection(ConstantesFirebase.FIRESTORE_CATEGORIAS)

            val querySnapshot = refCategorias.get().await()

            if( querySnapshot.documents.isNotEmpty() ){

                //val loja = documentSnapshot.toObject( Loja::class.java )
                //list( Categoria(), Categoria()... )
                val listaCategorias = querySnapshot.documents.mapNotNull { documentSnapshot ->
                    documentSnapshot.toObject( Categoria::class.java )
                }
                uiStatus.invoke(UIstatus.Sucesso( listaCategorias ))
            }else{
                uiStatus.invoke(UIstatus.Sucesso(emptyList()))
            }
        }catch (erroRecuperarLoja: Exception){
            uiStatus.invoke(UIstatus.Erro("Erro ao recuperar categorias"))
        }
    }
}