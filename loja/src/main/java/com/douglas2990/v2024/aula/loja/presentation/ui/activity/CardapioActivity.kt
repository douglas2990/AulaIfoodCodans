package com.douglas2990.v2024.aula.loja.presentation.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels

import androidx.appcompat.app.AppCompatActivity

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.douglas2990.v2024.aula.core.AlertaCarregamento
import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.core.exibirMensagem

import com.douglas2990.v2024.aula.core.navegarPara

import com.douglas2990.v2024.aula.loja.databinding.ActivityCardapioBinding
import com.douglas2990.v2024.aula.loja.domain.model.Produto

import com.douglas2990.v2024.aula.loja.presentation.ui.adapter.ProdutosAdapter
import com.douglas2990.v2024.aula.loja.presentation.viewmodel.ProdutoViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class CardapioActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityCardapioBinding.inflate(layoutInflater)
    }
    private lateinit var produtosAdapter: ProdutosAdapter
    private val alertaCarregamento by lazy {
        AlertaCarregamento(this)
    }

    private val produtoViewModel: ProdutoViewModel by viewModels()
    private val produtos = emptyList<Produto>()

    /*private val produtos = listOf(
        Produto(
            "",
            "McFlurry Choco&Cream Kopenhagen",
            "São opções para 3 pessoas, 1 (um) McLanche Feliz e 2 (duas) Mcofertas para você compartilhar com a família",
            129.90, 89.90,
            "https://static.ifood-static.com.br/image/upload/t_medium/pratos/0a0d6cdd-f04f-4909-aae6-fabb497f08b7/202409240440_2qavy0cisi9.png"
        ),
        Produto(
            "",
            "Chicken McNuggets 6 unidades + McFritas Média + Bebida",
            "Os frangos empanados mais irresistíveis do Mcdonald’s, McFritas Média e Bebida",
            129.90, 89.90,
            "https://static.ifood-static.com.br/image/upload/t_medium/pratos/0a0d6cdd-f04f-4909-aae6-fabb497f08b7/202409130733_ihjhiaewve.png"
        ),
        Produto(
            "",
            "Family Box 3 pessoas",
            "São opções para 3 pessoas, 1 (um) McLanche Feliz e 2 (duas) Mcofertas para você compartilhar com a família",
            129.90, 89.90,
            "https://static.ifood-static.com.br/image/upload/t_medium/pratos/0a0d6cdd-f04f-4909-aae6-fabb497f08b7/202410070914_4s1kndr84jw.png"
        ),
        Produto(
            "",
            "McOferta Média + McLanche Feliz",
            "São opções para 3 pessoas, 1 (um) McLanche Feliz e 2 (duas) Mcofertas para você compartilhar com a família",
            129.90, 89.90,
            "https://static.ifood-static.com.br/image/upload/t_medium/pratos/0a0d6cdd-f04f-4909-aae6-fabb497f08b7/202410070915_ahrrteejyq.png"
        ),
        Produto(
            "",
            "Family Box McOferta Média",
            "São opções para 3 pessoas, 1 (um) McLanche Feliz e 2 (duas) Mcofertas para você compartilhar com a família",
            129.90, 89.90,
            "https://static.ifood-static.com.br/image/upload/t_medium/pratos/0a0d6cdd-f04f-4909-aae6-fabb497f08b7/202410070915_ahrrteejyq.png"
        ),
    )*/

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView( binding.root )
        inicializar()
    }

    override fun onStart() {
        super.onStart()
        recuperarProdutos()
    }

    private fun recuperarProdutos() {
        produtoViewModel.listar { uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    val listaProdutos = uiStatus.dados
                    produtosAdapter.adicionarLista( listaProdutos )
                }
                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Carregando produtos")
                }
            }
        }
    }

    private fun inicializar() {
        inicializarRecyclerViewProdutos()
        inicializarToolbar()
        inicializarEventosClique()
    }

    private fun inicializarEventosClique() {
        with(binding){
            fabAdicionarProduto.setOnClickListener {
                navegarPara(CadastroProdutoActivity::class.java, false)
            }
        }
    }

    private fun inicializarRecyclerViewProdutos() {
        with(binding){
            produtosAdapter = ProdutosAdapter(
                onClickOpcional = { produto ->
                    val intent = Intent(applicationContext, CadastroOpcionaisActivity::class.java)
                    intent.putExtra("produto", produto)
                    startActivity(intent)
                },
                onClickEditar =  { produto ->
                    val intent = Intent(applicationContext, CadastroActivity::class.java)
                    intent.putExtra("idProduto", produto.id)
                    startActivity(intent)
                },
                onClickRemover = { produto ->  
                    exibirConfirmacaoRemocao( produto )
                }
            )
            produtosAdapter.adicionarLista( produtos )
            rvCardapio.adapter = produtosAdapter
            rvCardapio.layoutManager = LinearLayoutManager(
                applicationContext, RecyclerView.VERTICAL, false
            )
        }
    }

    private fun exibirConfirmacaoRemocao(produto: Produto) {

        MaterialAlertDialogBuilder(this)
            .setTitle("Confirmar exclusão do produto? ")
            .setMessage("Nome: ${produto.nome} preço: ${produto.preco}")
            .setPositiveButton("Confirmar exclusão"){ dialog, _ ->
                removerProduto( produto.id )
            }
            .setNegativeButton("Cancelar"){ dialog, _ ->
                dialog.dismiss()
            }
            .show()

    }

    private fun removerProduto( idProduto: String ) {
        produtoViewModel.remover( idProduto ){ uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    recuperarProdutos()
                    exibirMensagem("Produto removido com sucesso")
                }
                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Removendo produto")
                }
            }
        }
    }



    private fun inicializarToolbar() {
        val toolbar = binding.includeTbCardapio.tbPrincipalLoja
        setSupportActionBar( toolbar )

        supportActionBar?.apply {
            title = "Cardápio de produtos"
            setDisplayHomeAsUpEnabled(true)
        }

    }

}