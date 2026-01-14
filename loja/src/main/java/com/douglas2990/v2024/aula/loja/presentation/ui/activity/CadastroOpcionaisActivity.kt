package com.douglas2990.v2024.aula.loja.presentation.ui.activity

import android.Manifest
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.core.adicionarMascaraMoeda
import com.douglas2990.v2024.aula.core.esconderTeclado
import com.douglas2990.v2024.aula.core.exibirMensagem
import com.douglas2990.v2024.aula.core.formatarComoMoeda
import com.douglas2990.v2024.aula.core.moedaToDouble
import com.douglas2990.v2024.aula.loja.R
import com.douglas2990.v2024.aula.loja.databinding.ActivityCadastroOpcionaisBinding
import com.douglas2990.v2024.aula.loja.domain.model.Opcional
import com.douglas2990.v2024.aula.loja.domain.model.Produto
import com.douglas2990.v2024.aula.loja.domain.model.UploadStorage
import com.douglas2990.v2024.aula.loja.presentation.ui.adapter.OpcionaisAdapter
import com.douglas2990.v2024.aula.loja.presentation.viewmodel.OpcionalViewModel
import com.douglas2990.v2024.aula.core.util.ConstantesFirebase
import com.douglas2990.v2024.aula.core.AlertaCarregamento
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.permissionx.guolindev.PermissionX
import java.util.UUID

class CadastroOpcionaisActivity : AppCompatActivity() {
    private val binding by lazy {
        ActivityCadastroOpcionaisBinding.inflate(layoutInflater)
    }
    private val opcionais = listOf(
        Opcional(
            "",
            "",
            "Molho Especial",
            "Mussum Ipsum, cacilds vidis litro abertis. Atirei o pau no gatis, per gatis num morreus. Viva Forevi",
            5.90,
            "https://static.ifood-static.com.br/image/upload/t_medium/pratos/0a0d6cdd-f04f-4909-aae6-fabb497f08b7/202409130736_5kvz4acazhg.png"
        ),Opcional(
            "",
            "",
            "Queijo Cheddar",
            "Mussum Ipsum, cacilds vidis litro abertis. Atirei o pau no gatis, per gatis num morreus. Viva Forevi",
            4.90,
            "https://static.ifood-static.com.br/image/upload/t_medium/pratos/0a0d6cdd-f04f-4909-aae6-fabb497f08b7/202409130737_0m9j5wjqh4tf.png"
        ),Opcional(
            "",
            "",
            "Carne",
            "Mussum Ipsum, cacilds vidis litro abertis. Atirei o pau no gatis, per gatis num morreus. Viva Forevi",
            2.90,
            "https://static.ifood-static.com.br/image/upload/t_medium/pratos/0a0d6cdd-f04f-4909-aae6-fabb497f08b7/202409130737_bzesbpc3tg.png"
        ),Opcional(
            "",
            "",
            "Picles",
            "Mussum Ipsum, cacilds vidis litro abertis. Atirei o pau no gatis, per gatis num morreus. Viva Forevi",
            8.90,
            "https://static.ifood-static.com.br/image/upload/t_medium/pratos/0a0d6cdd-f04f-4909-aae6-fabb497f08b7/202409130737_2ak9ubvxbft.png"
        ),Opcional(
            "",
            "",
            "Alface",
            "Mussum Ipsum, cacilds vidis litro abertis. Atirei o pau no gatis, per gatis num morreus. Viva Forevi",
            7.90,
            "https://static.ifood-static.com.br/image/upload/t_medium/pratos/0a0d6cdd-f04f-4909-aae6-fabb497f08b7/202409130740_16axb3mm4lt.png"
        )
    )

    private lateinit var opcionaisAdapter: OpcionaisAdapter
    private val opcionalViewModel: OpcionalViewModel by viewModels()
    private val alertaCarregamento by lazy {
        AlertaCarregamento(this)
    }
    private  var produto: Produto? = null
    private var uriOpcional: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView( binding.root )
        inicializar()
        solicitarPermissoes()
    }

    override fun onStart() {
        super.onStart()
        produto?.let { produto ->
            recuperarOpcionais( produto.id )
        }
    }

    private fun inicializar() {
        inicializarDadosProduto()
        inicializarToolbar()
        inicializarOpcionais()
        inicializarEventosClique()
    }

    private fun inicializarEventosClique() {
        with(binding){
            btnSelecionarImagemOpcional.setOnClickListener {
                selecionarImagemOpcional.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            }

            btnSalvarOpcional.setOnClickListener { view ->

                view.esconderTeclado()
                //Remover Focus
                editNomeOpcional.clearFocus()
                editPrecoOpcional.clearFocus()
                editDescricaoOpcional.clearFocus()

                val nome = editNomeOpcional.text.toString()
                val preco = editNomeOpcional.moedaToDouble()
                val descricao = editDescricaoOpcional.text.toString()

                produto?.let { produto ->
                    val opcional = Opcional(
                        idProduto = produto.id, nome = nome,
                        descricao = descricao, preco = preco
                    )

                    val resultadoValidacao = validaDadosOpcional( opcional )
                    if( resultadoValidacao ){
                        salvarOpcional( opcional )
                    }else{
                        exibirMensagem("Preencha os campos de opcional")
                    }
                }

            }

        }
    }

    private fun salvarOpcional( opcional: Opcional ) {

        uriOpcional?.let { uri ->
            opcionalViewModel.salvar(
                UploadStorage(
                    ConstantesFirebase.STORAGE_OPCIONAIS,
                    UUID.randomUUID().toString(),
                    uri
                ), opcional
            ){ uiStatus ->
                when( uiStatus ){
                    is UIstatus.Erro -> {
                        alertaCarregamento.fechar()
                        exibirMensagem( uiStatus.erro )
                    }
                    is UIstatus.Sucesso -> {
                        alertaCarregamento.fechar()
                        limparDadosOpcional()
                        produto?.let {produto ->
                            recuperarOpcionais( produto.id )
                        }
                        exibirMensagem("Opcional salvo com sucesso!")
                    }
                    is UIstatus.Carregando -> {
                        alertaCarregamento.exibir("Salvando dados do Opcional")
                    }
                }
            }
        }

    }

    private fun recuperarOpcionais( idProduto: String ) {

        opcionalViewModel.listar( idProduto ){ uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    val listaOpcionais = uiStatus.dados
                    opcionaisAdapter.adicionarItens( listaOpcionais )
                }
                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Salvando dados do Opcional")
                }
            }
        }

    }


    private fun limparDadosOpcional() {
        uriOpcional = null
        with(binding){
            editNomeOpcional.setText("")
            editPrecoOpcional.setText("")
            editDescricaoOpcional.setText("")
            imageCapaOpcional.setImageDrawable(
                ContextCompat.getDrawable(
                    applicationContext, R.drawable.nao_disponivel
                )
            )
        }
    }


    private fun validaDadosOpcional(opcional: Opcional): Boolean {
        if( opcional.nome.isEmpty() ) return false
        if( opcional.descricao.isEmpty() ) return false
        if( opcional.preco == 0.0 ) return false
        if( uriOpcional == null ) return false
        return true
    }

    private val selecionarImagemOpcional = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ){ uri ->
        if( uri != null ){
            binding.imageCapaOpcional.setImageURI( uri )
            uriOpcional = uri
        }else{
            exibirMensagem("Nenhuma imagem foi selecionada para o produto!")
        }
    }

    private fun inicializarDadosProduto() {
        binding.editPrecoOpcional.adicionarMascaraMoeda()
        val bundle = intent.extras
        val produto = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            bundle?.getParcelable("produto", Produto::class.java)
        } else {
            bundle?.getParcelable("produto")
        }

        produto?.let {p ->
            binding.textDadosProduto.text = "${p.nome} - ${p.preco.formatarComoMoeda()}"
        }

    }

    private fun inicializarOpcionais() {

        with(binding){
            opcionaisAdapter = OpcionaisAdapter { opcional ->
                confirmarExclusao( opcional )
            }
            opcionaisAdapter.adicionarItens( opcionais )
            rvOpcionais.adapter = opcionaisAdapter
            rvOpcionais.layoutManager = LinearLayoutManager(
                applicationContext, RecyclerView.VERTICAL, false
            )
        }

    }

    private fun confirmarExclusao(opcional: Opcional) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Deseja realmente excluir o opcional?")
            .setMessage("[ ${opcional.nome} ] - ${opcional.preco.formatarComoMoeda()}")
            .setNegativeButton("Cancelar"){dialog, _ ->
                dialog.dismiss()
            }
            .setPositiveButton("Confirmar exclusão"){dialog, _ ->
                removerOpcional( opcional )
                dialog.dismiss()
            }
            .show()
    }

    private fun removerOpcional(opcional: Opcional) {

        opcionalViewModel.remover( opcional ){ uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    recuperarOpcionais( opcional.idProduto )
                }
                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Excluindo Opcional")
                }
            }
        }
    }

    private fun inicializarToolbar() {
        val toolbar = binding.includeTbOpcionais.tbPrincipalLoja
        setSupportActionBar( toolbar )

        supportActionBar?.apply {
            title = "Adicionar opcionais"
            setDisplayHomeAsUpEnabled(true)
        }

    }

    private fun solicitarPermissoes() {

        val listaPermissoes = mutableListOf<String>()

        //SOlicitar permissões de acordo com versões
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            listaPermissoes.add(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
            listaPermissoes.add(Manifest.permission.READ_MEDIA_IMAGES)
        }else if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            listaPermissoes.add(Manifest.permission.READ_MEDIA_IMAGES)
        }else{
            listaPermissoes.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        PermissionX.init(this)
            .permissions( listaPermissoes )
            .explainReasonBeforeRequest()
            .onExplainRequestReason { scope, permissoesNegadas ->
                scope.showRequestReasonDialog(
                    permissoesNegadas,
                    "As permissões são necessárias para configurar imagem para Opcional",
                    "Conceder permissões",
                    "Cancelar"
                )
            }
            .onForwardToSettings { scope, permissoesNegadas ->
                scope.showForwardToSettingsDialog(
                    permissoesNegadas,
                    "Você precisa conceder permissões manualmente em configurações!",
                    "Abrir configurações",
                    "Cancelar")
            }
            .request { todasConcedidas, permissoesConcedidas, permissoesNegadas ->
                if( !todasConcedidas ){
                    exibirMensagem("Permisões negadas, não é possível configurar imagem do opcional")
                }
            }

    }

}