package com.douglas2990.v2024.aula.loja.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.loja.data.remote.firebase.repository.produto.IProdutoRepository
import com.douglas2990.v2024.aula.loja.data.remote.firebase.repository.UploadRepository
import com.douglas2990.v2024.aula.loja.domain.model.Produto
import com.douglas2990.v2024.aula.loja.domain.model.UploadStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ProdutoViewModel @Inject constructor(
    private val uploadRepository: UploadRepository,
    private val produtoRepositoryImpl: IProdutoRepository
) : ViewModel() {


    fun remover(
        idProduto: String,
        uiStatus: (UIstatus<Boolean> )->Unit
    ){
        uiStatus.invoke( UIstatus.Carregando )
        viewModelScope.launch {
            produtoRepositoryImpl.remover( idProduto, uiStatus )
        }
    }

    fun recuperarProdutoPeloId(
        idProduto: String,
        uiStatus: (UIstatus<Produto> )->Unit
    ){
        uiStatus.invoke( UIstatus.Carregando )
        viewModelScope.launch {
            produtoRepositoryImpl.recuperarProdutoPeloId( idProduto, uiStatus )
        }
    }

    fun listar( uiStatus: (UIstatus<List<Produto>> )->Unit ){
        uiStatus.invoke( UIstatus.Carregando )
        viewModelScope.launch {
            produtoRepositoryImpl.listar( uiStatus )
        }
    }


    fun salvar(
        produto: Produto,
        uiStatus: (UIstatus<String>)->Unit
    ){
        uiStatus.invoke( UIstatus.Carregando )
        viewModelScope.launch {
            if( produto.id.isEmpty() ){//salvar
                produtoRepositoryImpl.salvar( produto, uiStatus )
            }else{//atualizar
                produtoRepositoryImpl.atualizar( produto, uiStatus )
            }
        }
    }

    fun uploadImagem(
        uploadStorage: UploadStorage,
        idProduto: String,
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
                val produto = Produto(
                    id = idProduto, url = urlImagem
                )

                if( idProduto.isEmpty() ){//salvar
                    produtoRepositoryImpl.salvar( produto, uiStatus )
                }else{//atualizar
                    produtoRepositoryImpl.atualizar( produto, uiStatus )
                }

            }else{
                uiStatus.invoke( UIstatus.Erro("Erro ao fazer Upload") )
            }
        }

    }

}