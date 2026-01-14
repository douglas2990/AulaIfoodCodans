package com.douglas2990.v2024.aula.aulaifood.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.douglas2990.v2024.aula.aulaifood.data.remote.firebase.repository.produto.IProdutoRepository
import com.douglas2990.v2024.aula.aulaifood.domain.model.Opcional
import com.douglas2990.v2024.aula.aulaifood.domain.model.Produto
import com.douglas2990.v2024.aula.aulaifood.domain.model.ProdutosSeparados
import com.douglas2990.v2024.aula.aulaifood.domain.usecase.produto.RecuperarProdutosPorTipoUseCase
import com.douglas2990.v2024.aula.core.UIstatus

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProdutoViewModel @Inject constructor(
    private val produtoRepositoryImpl: IProdutoRepository,
    private val recuperarProdutosPorTipoUseCase: RecuperarProdutosPorTipoUseCase
) : ViewModel() {

    /*fun recuperarProdutoPeloId(
        idProduto: String,
        uiStatus: (UIStatus<Produto> )->Unit
    ){
        uiStatus.invoke( UIStatus.Carregando )
        viewModelScope.launch {
            produtoRepositoryImpl.recuperarProdutoPeloId( idProduto, uiStatus )
        }
    }*/


    fun listarOpcionais(
        idLoja: String,
        idProduto: String,
        uiStatus: (UIstatus<List<Opcional>> )->Unit
    ){
        uiStatus.invoke( UIstatus.Carregando )
        viewModelScope.launch {
            produtoRepositoryImpl.listarOpcionais(
                idLoja, idProduto, uiStatus
            )
        }
    }


    fun listar(
        idLoja: String,
        uiStatus: (UIstatus<List<ProdutosSeparados>>)->Unit
    ){
        uiStatus.invoke( UIstatus.Carregando )
        viewModelScope.launch {
            //produtoRepositoryImpl.listar( idLoja, uiStatus )
            recuperarProdutosPorTipoUseCase(idLoja, uiStatus)
        }
    }

}