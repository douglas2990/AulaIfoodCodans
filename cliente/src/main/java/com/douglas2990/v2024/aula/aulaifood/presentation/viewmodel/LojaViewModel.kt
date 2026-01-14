package com.douglas2990.v2024.aula.aulaifood.presentation.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.douglas2990.v2024.aula.aulaifood.data.remote.firebase.repository.loja.ILojaRepository
import com.douglas2990.v2024.aula.aulaifood.domain.model.Loja
import com.douglas2990.v2024.aula.core.UIstatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

@HiltViewModel
class LojaViewModel @Inject constructor(
    private val lojaRepositoryImpl: ILojaRepository
) : ViewModel() {

    fun listar( uiStatus: (UIstatus<List<Loja>>)->Unit ){
        viewModelScope.launch {
            lojaRepositoryImpl.listar( uiStatus )
        }
    }

    fun recuperarDadosLoja(
        idLoja: String,
        uiStatus: (UIstatus<Loja>)->Unit
    ){
        uiStatus.invoke(UIstatus.Carregando)
        viewModelScope.launch {
            lojaRepositoryImpl.recuperarDadosLoja( idLoja, uiStatus )
        }
    }

}