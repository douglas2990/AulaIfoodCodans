package com.douglas2990.v2024.aula.aulaifood.domain.usecase.produto

import com.douglas2990.v2024.aula.aulaifood.data.remote.firebase.repository.produto.IProdutoRepository
import com.douglas2990.v2024.aula.aulaifood.data.remote.firebase.repository.produto.ProdutoRepositoryImpl
import com.douglas2990.v2024.aula.aulaifood.domain.model.Produto
import com.douglas2990.v2024.aula.aulaifood.domain.model.ProdutosSeparados
import com.douglas2990.v2024.aula.aulaifood.domain.model.TipoProduto
import com.douglas2990.v2024.aula.core.UIstatus
import javax.inject.Inject

class RecuperarProdutosPorTipoUseCase @Inject constructor(
    private val produtoRepositoryImpl: IProdutoRepository
){

    suspend operator fun invoke(
        idLoja: String,
        uiStatus: (UIstatus<List<ProdutosSeparados>>)-> Unit
    ){
        produtoRepositoryImpl.listar( idLoja ){ statusRetorno ->
            when( statusRetorno ){
                is UIstatus.Sucesso -> {
                    val listaProdutos = statusRetorno.dados

                    val produtoEmDestaque = listaProdutos
                        .filter { it.emDestaque==true }

                    val produtos = listaProdutos
                        .filter { it.emDestaque==false }

                    val produtosSeparados = listOf(
                        ProdutosSeparados(TipoProduto.PRODUTOS_EM_DESTAQUE, produtoEmDestaque),
                        ProdutosSeparados(TipoProduto.PRODUTOS, produtos),
                    )

                    uiStatus.invoke(UIstatus.Sucesso(produtosSeparados))

                }
                is UIstatus.Carregando -> uiStatus.invoke(UIstatus.Carregando )
                is UIstatus.Erro -> uiStatus.invoke(UIstatus.Erro( statusRetorno.erro ) )
            }
        }
    }


}