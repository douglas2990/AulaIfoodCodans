package com.douglas2990.v2024.aula.loja.data.remote.firebase.repository.produto

import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.loja.domain.model.Produto
import com.douglas2990.v2024.aula.core.util.ConstantesFirebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ProdutoRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseFirestore: FirebaseFirestore
) : IProdutoRepository {
    override suspend fun salvar(
        produto: Produto,
        uiStatus: (UIstatus<String>) -> Unit
    ) {
        try {

            val idLoja = firebaseAuth.currentUser?.uid ?:
            return uiStatus.invoke( UIstatus.Erro("Usuário não está logado") )

            val refProduto = firebaseFirestore
                .collection(ConstantesFirebase.FIRESTORE_PRODUTOS)
                .document( idLoja )
                .collection("itens")
                .document()

            val idProduto = refProduto.id
            produto.id = idProduto
            refProduto.set( produto ).await()

            uiStatus.invoke( UIstatus.Sucesso(idProduto) )

        }catch (erroAtualizarCampo: Exception){
            uiStatus.invoke(UIstatus.Erro("Erro ao atualizar dados do produto"))
        }

    }

    override suspend fun atualizar(
        produto: Produto,
        uiStatus: (UIstatus<String>) -> Unit
    ) {
        try {

            val idLoja = firebaseAuth.currentUser?.uid ?:
            return uiStatus.invoke( UIstatus.Erro("Usuário não está logado") )

            val refProduto = firebaseFirestore
                .collection(ConstantesFirebase.FIRESTORE_PRODUTOS)
                .document( idLoja )
                .collection("itens")
                .document( produto.id )

            refProduto.update( produto.toMap() ).await()

            uiStatus.invoke( UIstatus.Sucesso( produto.id ) )

        }catch (erroAtualizarCampo: Exception){
            uiStatus.invoke(UIstatus.Erro("Erro ao atualizar dados do produto"))
        }

    }

    override suspend fun listar(
        uiStatus: (UIstatus<List<Produto>>) -> Unit
    ) {
        try {

            val idLoja = firebaseAuth.currentUser?.uid ?:
            return uiStatus.invoke( UIstatus.Erro("Usuário não está logado") )

            val refProduto = firebaseFirestore
                .collection(ConstantesFirebase.FIRESTORE_PRODUTOS)
                .document( idLoja )
                .collection("itens")

            val querySnapshot = refProduto.get().await()

            if( querySnapshot.documents.isNotEmpty() ){
                val listaProdutos = querySnapshot.documents.mapNotNull { documentSnapshot ->
                    documentSnapshot.toObject( Produto::class.java )
                }
                uiStatus.invoke(UIstatus.Sucesso( listaProdutos ))
            }else{
                uiStatus.invoke(UIstatus.Sucesso(emptyList()))
            }
        }catch (erroRecuperarLoja: Exception){
            uiStatus.invoke(UIstatus.Erro("Erro ao recuperar produtos"))
        }
    }

    override suspend fun recuperarProdutoPeloId(
        idProduto: String,
        uiStatus: (UIstatus<Produto>) -> Unit
    ) {
        try {

            val idLoja = firebaseAuth.currentUser?.uid ?:
            return uiStatus.invoke( UIstatus.Erro("Usuário não está logado") )

            val refProduto = firebaseFirestore
                .collection(ConstantesFirebase.FIRESTORE_PRODUTOS)
                .document( idLoja )
                .collection("itens")
                .document( idProduto )

            val documentSnapshot = refProduto.get().await()
            if( documentSnapshot.exists() ){
                val produto = documentSnapshot.toObject( Produto::class.java )
                if(produto != null){
                    uiStatus.invoke(UIstatus.Sucesso(produto))
                }else{
                    uiStatus.invoke(UIstatus.Erro("Erro ao converter dados do produto"))
                }
            }else{
                uiStatus.invoke(UIstatus.Erro("Não existem dados para o produto"))
            }
        }catch (erroRecuperarLoja: Exception){
            uiStatus.invoke(UIstatus.Erro("Erro ao recuperar dados do produto"))
        }
    }

    override suspend fun remover(
        idProduto: String,
        uiStatus: (UIstatus<Boolean>) -> Unit
    ) {
        try {

            val idLoja = firebaseAuth.currentUser?.uid ?:
            return uiStatus.invoke( UIstatus.Erro("Usuário não está logado") )

            val refProduto = firebaseFirestore
                .collection(ConstantesFirebase.FIRESTORE_PRODUTOS)
                .document( idLoja )
                .collection("itens")
                .document( idProduto )

            refProduto.delete().await()
            uiStatus.invoke( UIstatus.Sucesso( true ) )

        }catch ( erroAtualizarCampo: Exception ){
            uiStatus.invoke(UIstatus.Erro("Erro ao remover produto"))
        }

    }
}

