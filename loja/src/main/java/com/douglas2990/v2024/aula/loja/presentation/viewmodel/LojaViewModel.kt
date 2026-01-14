package com.douglas2990.v2024.aula.loja.presentation.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.loja.data.remote.firebase.repository.loja.ILojaRepository
import com.douglas2990.v2024.aula.loja.data.remote.firebase.repository.UploadRepository
import com.douglas2990.v2024.aula.loja.domain.model.Categoria
import com.douglas2990.v2024.aula.loja.domain.model.Loja
import com.douglas2990.v2024.aula.loja.domain.model.UploadStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

@HiltViewModel
class LojaViewModel @Inject constructor(
    private val uploadRepository: UploadRepository,
    private val lojaRepositoryImpl: ILojaRepository
) : ViewModel() {

    fun atualizarLoja( loja: Loja, uiStatus: (UIstatus<Boolean>)->Unit ){
        uiStatus.invoke(UIstatus.Carregando)
        viewModelScope.launch {
            lojaRepositoryImpl.atualizarLoja( loja, uiStatus )
        }
    }


    // O ideal seria estar em uma categoria ViewModel
    fun recuperarCategorias( uiStatus: (UIstatus<List<Categoria>>)->Unit ){
            viewModelScope.launch {
                lojaRepositoryImpl.recuperarCategorias( uiStatus )
            }
        }

    fun recuperarDadosLoja( uiStatus: (UIstatus<Loja>)->Unit ){
        uiStatus.invoke(UIstatus.Carregando)
        viewModelScope.launch {
            lojaRepositoryImpl.recuperarDadosLoja( uiStatus )
        }
    }

    fun uploadImagem(
        uploadLoja: UploadStorage,
        uiStatus: (UIstatus<Boolean>)->Unit
    ){
        uiStatus.invoke(UIstatus.Carregando)
        viewModelScope.launch {
            val upload = async {
                uploadRepository.upload(
                    uploadLoja.local, uploadLoja.nomeImagem, uploadLoja.uriImagem
                )
            }
            val uiStatusUpload = upload.await()
            if( uiStatusUpload is UIstatus.Sucesso ){
                val urlImagem = uiStatusUpload.dados
                val campo: Map<String, Any>
                if( uploadLoja.nomeImagem == "imagem_perfil" ){
                    campo = mapOf("urlPerfil" to urlImagem)
                }else{
                    campo = mapOf("urlCapa" to urlImagem)
                }
                lojaRepositoryImpl.atualizarCampo(campo, uiStatus)
                //uiStatus.invoke( UIstatus.Sucesso(true) )
            }else{
                uiStatus.invoke( UIstatus.Erro("Erro ao fazer upload") )
            }
        }

    }

}