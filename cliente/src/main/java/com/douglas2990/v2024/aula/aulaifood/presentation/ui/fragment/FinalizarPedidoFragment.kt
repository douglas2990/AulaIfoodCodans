package com.douglas2990.v2024.aula.aulaifood.presentation.ui.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.douglas2990.v2024.aula.aulaifood.databinding.FragmentFinalizarPedidoBinding
import com.douglas2990.v2024.aula.aulaifood.domain.model.Produto
import com.douglas2990.v2024.aula.aulaifood.presentation.ui.adapter.ProdutosAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FinalizarPedidoFragment : Fragment() {

    private lateinit var binding: FragmentFinalizarPedidoBinding
    private lateinit var produtosAdapter: ProdutosAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = FragmentFinalizarPedidoBinding.inflate(
            inflater,
            container,
            false
        )

        inicializarProdutos()

        return binding.root
    }

    private fun inicializarProdutos() {
        with(binding){
            val orientacao = RecyclerView.VERTICAL
            produtosAdapter = ProdutosAdapter( orientacao ){}

            rvProdutosFinalizarPedido.adapter = produtosAdapter
            rvProdutosFinalizarPedido.layoutManager = LinearLayoutManager(
                context, orientacao, false
            )
        }
    }

}