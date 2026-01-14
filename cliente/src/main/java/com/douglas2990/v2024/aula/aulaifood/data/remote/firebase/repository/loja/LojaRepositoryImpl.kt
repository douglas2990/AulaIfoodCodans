package com.douglas2990.v2024.aula.aulaifood.data.remote.firebase.repository.loja

import com.douglas2990.v2024.aula.core.UIstatus

import com.douglas2990.v2024.aula.aulaifood.domain.model.Loja
import com.douglas2990.v2024.aula.core.util.ConstantesFirebase

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class LojaRepositoryImpl @Inject constructor(
    private val firebaseFirestore: FirebaseFirestore
) : ILojaRepository {

    override suspend fun recuperarDadosLoja(
        idLoja: String,
        uiStatus: (UIstatus<Loja>) -> Unit
    ) {
        try {

            val refLoja = firebaseFirestore
                .collection(ConstantesFirebase.FIRESTORE_LOJAS)
                .document( idLoja )

            val documentSnapshot = refLoja.get().await()
            if( documentSnapshot.exists() ){
                val loja = documentSnapshot.toObject( Loja::class.java )
                if(loja != null){
                    uiStatus.invoke(UIstatus.Sucesso(loja))
                }else{
                    uiStatus.invoke(UIstatus.Erro("Erro ao converter dados da loja"))
                }
            }else{
                uiStatus.invoke(UIstatus.Erro("Não existem dados para a loja"))
            }
        }catch (erroRecuperarLoja: Exception){
            uiStatus.invoke(UIstatus.Erro("Erro ao recuperar dados da loja"))
        }
    }

    override suspend fun listar(
        uiStatus: (UIstatus<List<Loja>>) -> Unit
    ) {
        try {

            val refLojas = firebaseFirestore
                .collection(ConstantesFirebase.FIRESTORE_LOJAS)

            val querySnapshot = refLojas.get().await()
            if( querySnapshot.documents.isNotEmpty() ){
                val lojas = querySnapshot.documents.mapNotNull { documentSnapshot ->
                    documentSnapshot.toObject( Loja::class.java )
                }
                uiStatus.invoke(UIstatus.Sucesso( lojas ))
            }else{
                uiStatus.invoke(UIstatus.Sucesso(emptyList()))
            }
        }catch (erroRecuperarLoja: Exception){
            uiStatus.invoke(UIstatus.Erro("Erro ao recuperar lojas"))
        }
    }

}