package com.douglas2990.v2024.aula.loja.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.loja.data.remote.firebase.repository.opcional.IOpcionalRepository
import com.douglas2990.v2024.aula.loja.data.remote.firebase.repository.UploadRepository
import com.douglas2990.v2024.aula.loja.domain.model.Opcional
import com.douglas2990.v2024.aula.loja.domain.model.UploadStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OpcionalViewModel @Inject constructor(
    private val uploadRepository: UploadRepository,
    private val opcionalRepository: IOpcionalRepository
) : ViewModel() {

    fun remover(
        opcional: Opcional,
        uiStatus: (UIstatus<Boolean> )->Unit
    ){
        uiStatus.invoke( UIstatus.Carregando )
        viewModelScope.launch {
            opcionalRepository.remover(opcional, uiStatus)
        }
    }


    fun listar(
        idProduto: String,
        uiStatus: (UIstatus<List<Opcional>> )->Unit
    ){
        uiStatus.invoke( UIstatus.Carregando )
        viewModelScope.launch {
            opcionalRepository.listar(idProduto, uiStatus)
        }
    }

    fun salvar(
        uploadStorage: UploadStorage,
        opcional: Opcional,
        uiStatus: (UIstatus<String>)->Unit
    ){
        uiStatus.invoke( UIstatus.Carregando )

        viewModelScope.launch {
            val upload = async {
                uploadRepository.upload(
                    uploadStorage.local, uploadStorage.nomeImagem, uploadStorage.uriImagem
                )
            }
            val uiStatusUpload = upload.await()
            if( uiStatusUpload is UIstatus.Sucesso ){
                val urlImagem = uiStatusUpload.dados
                opcional.url = urlImagem
                opcionalRepository.salvar( opcional, uiStatus )
            }else{
                uiStatus.invoke( UIstatus.Erro("Erro ao fazer Upload") )
            }
        }

    }

}