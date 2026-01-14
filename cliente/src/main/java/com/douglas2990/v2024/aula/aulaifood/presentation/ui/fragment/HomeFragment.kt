package com.douglas2990.v2024.aula.aulaifood.presentation.ui.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.denzcoskun.imageslider.constants.ScaleTypes
import com.denzcoskun.imageslider.models.SlideModel
import com.douglas2990.v2024.aula.aulaifood.R
import com.douglas2990.v2024.aula.aulaifood.databinding.FragmentHomeBinding
import com.douglas2990.v2024.aula.aulaifood.domain.model.FiltroCategoria
import com.douglas2990.v2024.aula.aulaifood.domain.model.Loja
import com.douglas2990.v2024.aula.aulaifood.presentation.ui.adapter.FiltroCategoriaAdapter
import com.douglas2990.v2024.aula.aulaifood.presentation.ui.adapter.LojasAdapter
import com.douglas2990.v2024.aula.aulaifood.presentation.viewmodel.LojaViewModel
import com.douglas2990.v2024.aula.core.AlertaCarregamento
import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.core.exibirMensagem
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var lojasAdapter: LojasAdapter
    private lateinit var ultimasLojasAdapter: LojasAdapter
    private val listaFiltrosCategoria = listOf(
        FiltroCategoria("Restaurantes", "https://static.ifood-static.com.br/image/upload/t_medium/discoveries/Restaurantes3_Vp9L.png?imwidth=128"),
        FiltroCategoria("Mercados", "https://static.ifood-static.com.br/image/upload/t_medium/discoveries/Mercados_nFei.png?imwidth=128"),
        FiltroCategoria("Farmácias", "https://static.ifood-static.com.br/image/upload/t_medium/discoveries/Farmacia_qyDE.png?imwidth=128"),
        FiltroCategoria("Pet", "https://static.ifood-static.com.br/image/upload/t_medium/discoveries/Pet_Y6fn.png?imwidth=128"),
        FiltroCategoria("Bebidas", "https://static.ifood-static.com.br/image/upload/t_medium/discoveries/Bebidas_jErY.png?imwidth=128"),
        FiltroCategoria("Shopping", "https://static.ifood-static.com.br/image/upload/t_medium/discoveries/floreseperfume_0FtC.png?imwidth=128"),
        FiltroCategoria("Gourgmet", "https://static.ifood-static.com.br/image/upload/t_medium/discoveries/Gourmet_1Dqv.png?imwidth=128"),
    )

    private lateinit var alertaCarregamento: AlertaCarregamento
    private val lojaViewModel: LojaViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = FragmentHomeBinding.inflate(
            inflater,
            container,
            false
        )

        inicializarFiltros()
        inicializarNotificacoes()
        inicializarFiltrosCategoria()
        inicialiarSlider()
        inicializarRecyclerviewLojas()
        inicializarRecyclerviewUltimasLojas()

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //carregar dados
        listarLojas()
    }

    private fun listarLojas() {

        alertaCarregamento = AlertaCarregamento( requireContext() )
        lojaViewModel.listar { uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    activity?.exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    val lojas = uiStatus.dados
                    lojasAdapter.adicionarLista(lojas)
                    ultimasLojasAdapter.adicionarLista( lojas )
                }
                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Carregando dados da loja")
                }
            }
        }
    }

    private fun inicializarFiltros() {

        val ordenacaoChecked = binding.chipFiltroOrdenacao.isChecked
        val entregaChecked = binding.chipEntregaGratis.isChecked

        binding.chipFiltroOrdenacao.setOnClickListener {
            val ordenacoes = arrayOf("Ordenação Padrão", "Crescente", "Decrescente")
            MaterialAlertDialogBuilder( requireContext() )
                .setTitle("Selecione ordenação")
                .setItems(ordenacoes){ _, posicao ->
                    val ordenacaoSelecionada = ordenacoes[posicao]
                    if( posicao == 0 ){
                        binding.chipFiltroOrdenacao.text = "Ordenação"
                    }else{
                        binding.chipFiltroOrdenacao.text = ordenacaoSelecionada
                    }
                }.show()
        }

    }

    private fun inicializarRecyclerviewUltimasLojas() {
        with(binding){
            val orientacao = RecyclerView.HORIZONTAL
            ultimasLojasAdapter = LojasAdapter( orientacao ){ loja ->
                val acao = HomeFragmentDirections.actionHomeFragmentToLojaFragment( loja )
                findNavController().navigate( acao )
            }
            rvUltimasLojas.adapter = ultimasLojasAdapter
            rvUltimasLojas.layoutManager = LinearLayoutManager(
                context, orientacao, false
            )
        }
    }

    private fun inicializarRecyclerviewLojas() {
        with(binding){
            val orientacao = RecyclerView.VERTICAL
            lojasAdapter = LojasAdapter( orientacao ){ loja ->
 /*               val navController = findNavController()
                navController.navigate(R.id.action_homeFragment_to_lojaFragment)*/

                val acao = HomeFragmentDirections.actionHomeFragmentToLojaFragment( loja )
                findNavController().navigate( acao )
            }
            rvLojas.adapter = lojasAdapter
            rvLojas.layoutManager = LinearLayoutManager(
                context, orientacao, false
            )
        }
    }

    private fun inicializarFiltrosCategoria() {
        with(binding){
            val filtroCategoriaAdapter = FiltroCategoriaAdapter()
            rvFiltroCategoria.adapter = filtroCategoriaAdapter
            rvFiltroCategoria.layoutManager = GridLayoutManager(
                context, 4
            )
            filtroCategoriaAdapter.adicionarItens( listaFiltrosCategoria )

        }
    }

    private fun inicializarNotificacoes() {

        val menuItem = binding.tbHome.menu.findItem( R.id.item_notificacao )
        val textTotalNotificacoes = menuItem
            .actionView?.findViewById<TextView>(R.id.textTotalNotificacoes)

        textTotalNotificacoes?.text = "6"

    }

    private fun inicialiarSlider() {

        val tipoEscalaImagem = ScaleTypes.CENTER_CROP
        val listaSlides = ArrayList<SlideModel>()
        listaSlides.add( SlideModel(
            "https://static.ifood-static.com.br/image/upload/t_high/discoveries/1908SMHOUSE12788PromotionsEntregaGratiscapaprincipal_VvdQ.png?imwidth=1920",
            //title = "Título para o slide",
            //scaleType = tipoEscalaImagem
        ) )

        listaSlides.add( SlideModel(
            "https://static.ifood-static.com.br/image/upload/t_high/discoveries/CapaPrincipalGenericoPedeiFoodJaRoxo_kpHr.png?imwidth=1920",
        ) )

        listaSlides.add( SlideModel(
            "https://static.ifood-static.com.br/image/upload/t_high/discoveries/0501CampanhavoltaasaulasiFoodShoppingCapa2_t4UE.png?imwidth=1920",
        ) )

        binding.imageSlider.setImageList( listaSlides, tipoEscalaImagem )
        //binding.imageSlider.setSlideAnimation( AnimationTypes.CUBE_IN )
        /*binding.imageSlider.setItemClickListener(object : ItemClickListener {
            override fun doubleClick(position: Int) {

            }

            override fun onItemSelected(position: Int) {
                Toast.makeText(context, "posição: $position", Toast.LENGTH_SHORT).show()
            }

        })*/


    }

}