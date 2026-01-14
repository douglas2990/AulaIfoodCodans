package com.douglas2990.v2024.aula.loja.data.remote.firebase.repository

import android.net.Uri
import com.douglas2990.v2024.aula.core.UIstatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UploadRepository @Inject constructor(
    private val firebaseStorage: FirebaseStorage,
    private val firebaseAuth: FirebaseAuth
) {

    suspend fun upload(
        local:String, nomeImagem: String, uriImagem: Uri
    ) : UIstatus<String> {

        try {
           val idLoja = firebaseAuth.currentUser?.uid ?:
           return UIstatus.Erro("Não existe usuário logado")

           val lojasRef = firebaseStorage
               .getReference(local)
               .child(idLoja)
               .child(nomeImagem)

           lojasRef.putFile( uriImagem ).await()

            val uriImagem = lojasRef.downloadUrl.await().toString()
            return UIstatus.Sucesso(uriImagem)

       }catch (erroUploadImagem: Exception){
           return UIstatus.Erro("Erro ao fazer upload")
       }

    }

}