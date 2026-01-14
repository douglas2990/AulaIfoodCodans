package com.douglas2990.v2024.aula.aulaifood.presentation.ui.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.douglas2990.v2024.aula.aulaifood.R
import com.douglas2990.v2024.aula.aulaifood.databinding.FragmentBuscaBinding
import com.douglas2990.v2024.aula.aulaifood.domain.model.Loja
import com.douglas2990.v2024.aula.aulaifood.presentation.ui.adapter.LojasAdapter
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class BuscaFragment : Fragment() {

    private lateinit var binding: FragmentBuscaBinding
    private lateinit var lojasAdapter: LojasAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentBuscaBinding.inflate(
            inflater,
            container,
            false
        )
        inicializarLojas()
        return binding.root
    }

    private fun inicializarLojas() {
        with(binding){
            val orientacao = RecyclerView.VERTICAL
            lojasAdapter = LojasAdapter( orientacao ){ loja ->
                val navController = findNavController()
                navController.navigate(R.id.action_buscaFragment_to_lojaFragment)
            }
            //lojasAdapter.adicionarLista( lojas )
            rvBuscaLojas.adapter = lojasAdapter
            rvBuscaLojas.layoutManager = LinearLayoutManager(
                context, orientacao, false
            )
        }
    }

}