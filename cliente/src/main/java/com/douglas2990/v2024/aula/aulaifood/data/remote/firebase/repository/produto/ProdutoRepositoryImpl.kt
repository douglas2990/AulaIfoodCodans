package com.douglas2990.v2024.aula.aulaifood.data.remote.firebase.repository.produto

import com.douglas2990.v2024.aula.aulaifood.domain.model.Opcional
import com.douglas2990.v2024.aula.aulaifood.domain.model.Produto
import com.douglas2990.v2024.aula.core.UIstatus

import com.douglas2990.v2024.aula.core.util.ConstantesFirebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ProdutoRepositoryImpl @Inject constructor(
    private val firebaseFirestore: FirebaseFirestore
) : IProdutoRepository {

    override suspend fun listarOpcionais(
        idLoja: String,
        idProduto: String,
        uiStatus: (UIstatus<List<Opcional>>) -> Unit
    ) {
        try {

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
            uiStatus.invoke(UIstatus.Erro("Erro ao recuperar opcionais"))
        }
    }

    override suspend fun listar(
        idLoja: String,
        uiStatus: (UIstatus<List<Produto>>) -> Unit
    ) {
        try {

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
        idLoja: String,
        idProduto: String,
        uiStatus: (UIstatus<Produto>) -> Unit
    ) {
        try {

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

}
