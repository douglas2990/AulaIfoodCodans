package com.douglas2990.v2024.aula.aulaifood.presentation.ui.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.douglas2990.v2024.aula.aulaifood.R
import com.douglas2990.v2024.aula.aulaifood.databinding.FragmentPedidosBinding
import com.douglas2990.v2024.aula.aulaifood.domain.model.PedidoHistorico
import com.douglas2990.v2024.aula.aulaifood.presentation.ui.adapter.PedidosHistoricoAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PedidosFragment: Fragment() {

    private lateinit var binding: FragmentPedidosBinding
    private val pedidosHistorico = listOf(
        PedidoHistorico(
            "10/10/2025",
            "MC Donalds",
            "https://static.ifood-static.com.br/image/upload/t_medium/logosgde/7308ef94-eef3-4734-9c77-1b3cfc6446d3/202408251256_YFY6.png?imwidth=128",
            listOf("Quarteirão", "Coca-cola")
        ),PedidoHistorico(
            "10/09/2025",
            "China InBox",
            "https://static.ifood-static.com.br/image/upload/t_medium/logosgde/b79cdf4c-b622-4e26-8a34-2034aa1db04e/202311131547_CJRJ.png?imwidth=128",
            listOf("Frango teriaki", "Suco de laranja", "Torta de limão")
        ),PedidoHistorico(
            "25/08/2025",
            "Poke Garden",
            "https://static.ifood-static.com.br/image/upload/t_medium/logosgde/2431e9f3-4494-4506-8ea2-cbc4f604e247/202302271013_lGzm_i.jpg?imwidth=128",
            listOf("Combo Rodízio em casa")
        ),PedidoHistorico(
            "10/08/2025",
            "MC Donalds",
            "https://static.ifood-static.com.br/image/upload/t_medium/logosgde/7308ef94-eef3-4734-9c77-1b3cfc6446d3/202408251256_YFY6.png?imwidth=128",
            listOf("Quarteirão", "Coca-cola")
        ),
    )
    private lateinit var pedidosHistoricoAdapter: PedidosHistoricoAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = FragmentPedidosBinding.inflate(
            inflater,
            container,
            false
        )
        inicializarPedidosHistorico()
        return binding.root

    }

    private fun inicializarPedidosHistorico() {
        with(binding){
            pedidosHistoricoAdapter = PedidosHistoricoAdapter { pedidosHistorico ->

            }
            pedidosHistoricoAdapter.adicionarItens( pedidosHistorico )
            rvPedidosHistorico.adapter = pedidosHistoricoAdapter
            rvPedidosHistorico.layoutManager = LinearLayoutManager(
                context, RecyclerView.VERTICAL, false
            )
        }
    }

}