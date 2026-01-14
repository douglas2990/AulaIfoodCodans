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
import com.douglas2990.v2024.aula.aulaifood.databinding.FragmentProdutoBinding
import com.douglas2990.v2024.aula.aulaifood.domain.model.Loja
import com.douglas2990.v2024.aula.aulaifood.domain.model.Opcional
import com.douglas2990.v2024.aula.aulaifood.domain.model.Produto
import com.douglas2990.v2024.aula.aulaifood.presentation.ui.adapter.OpcionaisAdapter
import com.douglas2990.v2024.aula.aulaifood.presentation.ui.adapter.ProdutosAdapter
import com.douglas2990.v2024.aula.aulaifood.presentation.viewmodel.ProdutoViewModel
import com.douglas2990.v2024.aula.core.AlertaCarregamento
import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.core.exibirMensagem
import com.douglas2990.v2024.aula.core.formatarComoMoeda
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class ProdutoFragment : Fragment() {

    private lateinit var binding: FragmentProdutoBinding


    private lateinit var opcionaisAdapter: OpcionaisAdapter
    private val produtoFragmentArgs: ProdutoFragmentArgs by navArgs()
    private lateinit var loja: Loja
    private lateinit var produto: Produto
    private val produtoViewModel: ProdutoViewModel by viewModels()
    private val alertaCarregamento by lazy {
        AlertaCarregamento(requireContext())
    }





    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = FragmentProdutoBinding.inflate(
            inflater,
            container,
            false
        )

        inicializarOpcionais()
        inicializarEventosClique()

        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        exibirDadosProduto()
        listarOpcionais()
    }

    private fun listarOpcionais() {
        produtoViewModel.listarOpcionais(
            loja.idLoja, produto.id
        ){ uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    activity?.exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    val opcionais = uiStatus.dados
                    opcionaisAdapter.adicionarItens( opcionais )
                }
                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Carregando dados de Opcionais")
                }
            }
        }
    }

    private fun exibirDadosProduto() {
        loja = produtoFragmentArgs.loja
        produto = produtoFragmentArgs.produto

        if( produto.url.isNotEmpty() ){
            Picasso.get()
                .load( produto.url)
                .into(binding.imageCapaProduto)
        }

        if( produto.nome.isNotEmpty() ){
            binding.textNomeProdutoDetalhe.text = produto.nome
        }

        if( produto.descricao.isNotEmpty() ){
            binding.textDescricaoProdutoDetalhe.text = produto.descricao
        }
        if( produto.emDestaque == true){
            binding.textPrecoProdutoDetalhe.text = produto.precoDestaque.formatarComoMoeda()
        }else{
            binding.textPrecoProdutoDetalhe.text = produto.preco.formatarComoMoeda()
        }

    }

    private fun inicializarOpcionais() {
        with(binding){
            opcionaisAdapter = OpcionaisAdapter()
            rvOpcionaisProdutoDetalhe.adapter = opcionaisAdapter
            rvOpcionaisProdutoDetalhe.layoutManager = LinearLayoutManager(
                context, RecyclerView.VERTICAL, false
            )
        }

    }

    private fun inicializarEventosClique() {
        val naController = findNavController()
        binding.btnProdutoVoltar.setOnClickListener {
            naController.popBackStack()
        }
        binding.btnProdutoVoltar.setOnClickListener {
            naController.navigate(R.id.lojaFragment)
        }
    }


}