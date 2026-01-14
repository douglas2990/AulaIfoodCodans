package com.douglas2990.v2024.aula.aulaifood.presentation.ui.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.douglas2990.v2024.aula.aulaifood.R
import com.douglas2990.v2024.aula.aulaifood.databinding.FragmentLojaBinding
import com.douglas2990.v2024.aula.aulaifood.domain.model.Loja
import com.douglas2990.v2024.aula.aulaifood.domain.model.Produto
import com.douglas2990.v2024.aula.aulaifood.domain.model.TipoProduto
import com.douglas2990.v2024.aula.aulaifood.presentation.ui.adapter.ProdutosAdapter
import com.douglas2990.v2024.aula.aulaifood.presentation.viewmodel.ProdutoViewModel
import com.douglas2990.v2024.aula.core.AlertaCarregamento
import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.core.exibirMensagem
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LojaFragment : Fragment() {

    private lateinit var binding: FragmentLojaBinding

    private lateinit var produtosAdapter: ProdutosAdapter
    private lateinit var produtosAdapterDestaque: ProdutosAdapter
    private val lojaFragmentArgs: LojaFragmentArgs by navArgs()
    private val alertaCarregamento by lazy {
        AlertaCarregamento( requireContext() )
    }
    private val produtoViewModel: ProdutoViewModel by viewModels()
    private lateinit var loja: Loja

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = FragmentLojaBinding.inflate(
            inflater,
            container,
            false
        )

        inicialiarEventosClique()
        inicializarProdutosDestaque()
        inicializarProdutos()

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        exibirDadosLoja()
        listarProdutos()
    }

    private fun listarProdutos() {
        produtoViewModel.listar( loja.idLoja ) { uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    activity?.exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    val produtosSeparados = uiStatus.dados

                    val produtosEmDestaque = produtosSeparados
                        .find {
                            it.tipo== TipoProduto.PRODUTOS_EM_DESTAQUE
                        }?.lista ?: emptyList()

                    val produtos = produtosSeparados
                        .find {
                            it.tipo== TipoProduto.PRODUTOS
                        }?.lista ?: emptyList()

                    produtosAdapter.adicionarLista( produtos )
                    produtosAdapterDestaque.adicionarLista( produtos )
                }
                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Carregando produtos")
                }
            }
        }
    }

    private fun exibirDadosLoja() {

        loja = lojaFragmentArgs.loja
        if( loja.urlCapa.isNotEmpty() ){
            Picasso.get()
                .load(loja.urlCapa)
                .into(binding.imageCapaLoja)
        }

        if( loja.urlPerfil.isNotEmpty() ){
            Picasso.get()
                .load(loja.urlPerfil)
                .into(binding.imagePerfilLoja)
        }

        if( loja.nome.isNotEmpty() ){
            binding.textNomeLoja.text = loja.nome
        }

        if( loja.categoria.isNotEmpty() ){
            binding.textCategoriaLoja.text = loja.categoria
        }

    }

    private fun inicializarProdutosDestaque() {
        with(binding){
            val orientacao = RecyclerView.HORIZONTAL
            produtosAdapterDestaque = ProdutosAdapter( orientacao ){ produto ->
                val acao = LojaFragmentDirections.actionLojaFragmentToProdutoFragment(
                    produto = produto,
                    loja = loja
                )
                findNavController().navigate( acao )
            }

            rvDestaqueProdutosLoja.adapter = produtosAdapterDestaque
            rvDestaqueProdutosLoja.layoutManager = LinearLayoutManager(
                context, orientacao, false
            )
        }
    }

    private fun inicializarProdutos() {
        with(binding){
            val orientacao = RecyclerView.VERTICAL
            produtosAdapter = ProdutosAdapter( orientacao ){ produto ->
                val acao = LojaFragmentDirections.actionLojaFragmentToProdutoFragment(
                    produto = produto,
                    loja = loja
                )
                findNavController().navigate( acao )
            }
            rvProdutosLoja.adapter = produtosAdapter
            rvProdutosLoja.layoutManager = LinearLayoutManager(
                context, orientacao, false
            )
        }
    }

    private fun inicialiarEventosClique() {
        val navController = findNavController()

        binding.btnLojaVoltar.setOnClickListener {
            navController.navigate(R.id.homeFragment)
        }

        binding.btnVerItensFinalizarPedido.setOnClickListener {
            navController.navigate(R.id.action_lojaFragment_to_finalizarPedidoFragment)
        }

    }

}