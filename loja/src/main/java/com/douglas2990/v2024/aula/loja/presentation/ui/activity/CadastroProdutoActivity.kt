package com.douglas2990.v2024.aula.loja.presentation.ui.activity

import android.Manifest
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.douglas2990.v2024.aula.core.AlertaCarregamento
import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.core.adicionarMascaraMoeda
import com.douglas2990.v2024.aula.core.esconderTeclado
import com.douglas2990.v2024.aula.core.exibirMensagem
import com.douglas2990.v2024.aula.core.formatarComoMoeda
import com.douglas2990.v2024.aula.core.moedaToDouble
import com.douglas2990.v2024.aula.core.navegarPara
import com.douglas2990.v2024.aula.loja.databinding.ActivityCadastroProdutoBinding
import com.douglas2990.v2024.aula.loja.domain.model.Produto
import com.douglas2990.v2024.aula.loja.domain.model.UploadStorage
import com.douglas2990.v2024.aula.loja.presentation.viewmodel.ProdutoViewModel
import com.douglas2990.v2024.aula.core.util.ConstantesFirebase
import com.permissionx.guolindev.PermissionX
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import java.util.UUID

@AndroidEntryPoint
class CadastroProdutoActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityCadastroProdutoBinding.inflate( layoutInflater )
    }

    private val alertaCarregamento by lazy {
        AlertaCarregamento(this)
    }

    private val produtoViewModel: ProdutoViewModel by viewModels()
    private var idProduto = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView( binding.root )
        inicializar()
        solicitarPermissoes()

    }

    override fun onStart() {
        super.onStart()
        recuperarDadosProduto()
    }

    private fun recuperarDadosProduto() {
        if( idProduto.isNotEmpty() ){
            produtoViewModel.recuperarProdutoPeloId( idProduto ){ uiStatus ->
                when( uiStatus ){
                    is UIstatus.Erro -> {
                        alertaCarregamento.fechar()
                        exibirMensagem( uiStatus.erro )
                    }
                    is UIstatus.Sucesso -> {
                        alertaCarregamento.fechar()
                        val produto = uiStatus.dados
                        exibirDadosProduto( produto )
                    }
                    is UIstatus.Carregando -> {
                        alertaCarregamento.exibir("Carregando dados do produto")
                    }
                }
            }
        }
    }

    private fun exibirDadosProduto(produto: Produto) {

        if( produto.url.isNotEmpty() ){
            Picasso.get()
                .load( produto.url )
                .into( binding.imageCapaProduto )
        }

        if( produto.nome.isNotEmpty() ){
            binding.editNomeProduto.setText( produto.nome )
        }

        if( produto.descricao.isNotEmpty() ){
            binding.editDescricaoProduto.setText( produto.nome )
        }

        if( produto.preco >= 0.0 ){
            binding.editPrecoProduto.setText( produto.preco.formatarComoMoeda() )
        }

        if( produto.emDestaque == true ){
            binding.switchProdutoEmDestaque.isChecked = true
            binding.tlPrecoDestaque.visibility = View.VISIBLE
            if( produto.precoDestaque >= 0.0 ){
                binding.editPrecoDestaqueProduto.setText( produto.precoDestaque.formatarComoMoeda() )
            }
        }else{
            binding.switchProdutoEmDestaque.isChecked = false
        }

    }


    private fun solicitarPermissoes() {
        val listaPermissoes = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            listaPermissoes.add(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
            listaPermissoes.add(Manifest.permission.READ_MEDIA_IMAGES)

        }else if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            listaPermissoes.add(Manifest.permission.READ_MEDIA_IMAGES)
        }else{
            listaPermissoes.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        PermissionX.init(this)
            .permissions(listaPermissoes)
            .explainReasonBeforeRequest()
            .onExplainRequestReason{ scope, permissoesNegadas ->
                scope.showRequestReasonDialog(
                    permissoesNegadas,
                    "As permissões são necessárias para configurar imagens para a loja",
                    "Conceder permissões",
                    "Cancelar")
            }
            .onForwardToSettings { scope, permissoesNegadas ->
                scope.showForwardToSettingsDialog(
                    permissoesNegadas,
                    "You precisa conceder permissões manualmente em configurações",
                    "Abrir configurações",
                    "Cancelar")

            }
            .request { todasConcedidas, permissoesConcedidas, permissoesNegadas ->
                if( !todasConcedidas ){
                    exibirMensagem( "Permisões negadas, não é possivel configurar imagem de perfil e capa" )
                }

            }
    }

    private fun inicializar() {

        val bundle = intent.extras
        idProduto = bundle?.getString("idProduto") ?: ""

        inicializarEventoClique()
        inicializarMascaraMoeda()
    }

    private fun inicializarMascaraMoeda() {

        binding.editPrecoProduto.adicionarMascaraMoeda(
            local = Locale("pt","BR"),
            maximoDigitosDecimais = 2,
            simboloMoedaCustomizado = "R$",
            maximoDigitos = 7
        )
        binding.editPrecoDestaqueProduto.adicionarMascaraMoeda(
            local = Locale("pt","BR"),
            maximoDigitosDecimais = 2,
            simboloMoedaCustomizado = "R$",
            maximoDigitos = 7
        )

    }

    private val selecionarImagemProduto = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ){ uri ->
        if( uri != null ){
            binding.imageCapaProduto.setImageURI( uri )
            //Upload da imagem
            uploadImagemProduto(uri)
        }else {
            exibirMensagem("Nenhuma imagem foi selecionada para o produto !")
        }

    }

    private fun uploadImagemProduto(uri: Uri) {
        produtoViewModel.uploadImagem(
            UploadStorage(
                ConstantesFirebase.STORAGE_PRODUTOS,
                UUID.randomUUID().toString(),
                uri
            ), idProduto
        ){ uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    idProduto = uiStatus.dados
                    exibirMensagem("Imagem do produto atualizada com sucesso!")
                }

                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Fazendo upload da imagem de produto")
                }
            }
        }

    }

    private fun inicializarEventoClique() {
        with(binding){
            btnCadastroProdutoVoltar.setOnClickListener {
                navegarPara(CardapioActivity::class.java)
            }
            btnSelecionarImagemProduto.setOnClickListener {
                selecionarImagemProduto.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            }

            // Esconder preço de destaque
            switchProdutoEmDestaque.setOnClickListener {
                if( switchProdutoEmDestaque.isChecked ){
                    tlPrecoDestaque.visibility = View.VISIBLE
                    editPrecoDestaqueProduto.setText("")
                }else {
                    tlPrecoDestaque.visibility = View.GONE
                    editPrecoDestaqueProduto.setText("")

                }
            }

            //Cadastrar o produto
            btnSalvarProduto.setOnClickListener { view ->

                view.esconderTeclado()

                //Remover Focus
                editNomeProduto.clearFocus()
                editDescricaoProduto.clearFocus()
                editPrecoProduto.clearFocus()
                editPrecoDestaqueProduto.clearFocus()

                val nome = editNomeProduto.text.toString()
                val descricao = editDescricaoProduto.text.toString()
                val preco = editPrecoProduto.moedaToDouble()
                val precoDestaque = editPrecoDestaqueProduto.moedaToDouble()//"" para 0.0
                val emDestaque = switchProdutoEmDestaque.isChecked

                val produto = Produto(
                    id = idProduto, nome = nome, descricao = descricao,
                    preco = preco, precoDestaque = precoDestaque, emDestaque = emDestaque
                )

                val retornoValidacao = validarCampos( produto )
                if( retornoValidacao ){
                    cadastrarProduto( produto )
                }else{
                    exibirMensagem("Preencha os campos do produto")
                }

            }

        }
    }

    private fun cadastrarProduto(produto: Produto) {

        produtoViewModel.salvar( produto ){ uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    idProduto = uiStatus.dados
                    exibirMensagem("Produto atualizado com sucesso!")
                }
                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Atualizando dados do produto")
                }
            }
        }

    }

    private fun validarCampos( produto: Produto ) : Boolean {

        if( produto.nome.isEmpty() ) return false
        if( produto.descricao.isEmpty() ) return false
        if( produto.preco <= 0.0 ) return false
        if( produto.emDestaque == true ){
            if( produto.precoDestaque <= 0.0 ) return false
        }

        return true

    }



}