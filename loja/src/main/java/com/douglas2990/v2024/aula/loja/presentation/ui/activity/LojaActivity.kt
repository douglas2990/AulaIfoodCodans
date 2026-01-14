package com.douglas2990.v2024.aula.loja.presentation.ui.activity

import android.Manifest
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.douglas2990.v2024.aula.core.AlertaCarregamento
import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.core.esconderTeclado
import com.douglas2990.v2024.aula.core.exibirMensagem
import com.douglas2990.v2024.aula.core.navegarPara
import com.douglas2990.v2024.aula.loja.databinding.ActivityLojaBinding
import com.douglas2990.v2024.aula.loja.domain.model.Categoria
import com.douglas2990.v2024.aula.loja.domain.model.Loja
import com.douglas2990.v2024.aula.loja.domain.model.UploadStorage
import com.douglas2990.v2024.aula.loja.presentation.viewmodel.LojaViewModel
import com.douglas2990.v2024.aula.core.util.ConstantesFirebase
import com.permissionx.guolindev.PermissionX
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LojaActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityLojaBinding.inflate( layoutInflater )
    }

    private val alertaCarregamento by lazy {
        AlertaCarregamento(this)
    }

    private val lojaViewModel: LojaViewModel by viewModels()
    private lateinit var spinnerAdapter: ArrayAdapter<String>
    private lateinit var listaCategorias: List<Categoria>


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView( binding.root )
        inicializar()
        solicitarPermissoes()
    }

    override fun onStart() {
        super.onStart()
        carregarDados()
    }

    private fun carregarDados() {

        lojaViewModel.recuperarDadosLoja {uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    val loja = uiStatus.dados
                    val idCategoria = loja.idCategoria
                    exibirDadosLoja( loja )
                    carregarCategorias( idCategoria )
                }

                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Carregando dados da loja")
                }

            }

        }

    }

    private fun carregarCategorias(idCategoria: String) {

        lojaViewModel.recuperarCategorias { uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {

                    listaCategorias = uiStatus.dados
                    val listaSpinnerCategorias = mutableListOf("Selecione uma categoria")
                    listaSpinnerCategorias.addAll(
                        listaCategorias.map { it.nome }
                    )

                    spinnerAdapter.clear()
                    spinnerAdapter.addAll( listaSpinnerCategorias )

                    //Marcação da categorias selecionada
                    val posicaoSpinner = listaCategorias
                        .indexOfFirst { it.id == idCategoria}

                    binding.spinnerCategoriaLoja.setSelection( posicaoSpinner + 1 )



                }
                is UIstatus.Carregando -> {
                    spinnerAdapter.clear()
                    spinnerAdapter.addAll( mutableListOf("Carregando") )
                }
            }
        }


    }

    private fun exibirDadosLoja( loja: Loja ) {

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

        if ( loja.nome.isNotEmpty() ){
            binding.editNomeLoja.setText(loja.nome)
        }

        if ( loja.razaoSocial.isNotEmpty() ){
            binding.editRazaoSocialLoja.setText(loja.razaoSocial)
        }

        if( loja.cnpj.isNotEmpty() ){
            binding.editCnpjLoja.setText( loja.cnpj )
        }

        if( loja.sobreEmpresa.isNotEmpty() ){
            binding.editSobreLoja.setText( loja.sobreEmpresa )
        }

        if( loja.telefone.isNotEmpty() ){
            binding.editTelefoneLoja.setText( loja.telefone )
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
        inicializarSpinnerCategorias()
        inicializarEventosClique()
        inicializarObservaveis()
    }

    private fun inicializarSpinnerCategorias() {

        spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            mutableListOf()
        )
        binding.spinnerCategoriaLoja.adapter = spinnerAdapter

        // Marcação 


    }

    private val selecionarImagemCapa = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ){ uri ->
        if( uri != null ){
            binding.imageCapaLoja.setImageURI( uri )
            //Upload da imagem
            uploadImagemCapa(uri)
        }else {
            exibirMensagem("Nenhuma imagem foi selecionada para capa !")
        }

    }



    private val selecionarImagemPerfil = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ){ uri ->
        if( uri != null ){
            binding.imagePerfilLoja.setImageURI( uri )
            //Upload da imagem
            uploadImagemPerfil(uri)
        }else {
            exibirMensagem("Nenhuma imagem foi selecionada para perfil !")
        }

    }

    private fun uploadImagemCapa(uri: Uri) {
        lojaViewModel.uploadImagem(
            UploadStorage(
                ConstantesFirebase.STORAGE_LOJAS,
                "imagem_capa",
                uri
            )
        ){ uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    exibirMensagem("Imagem de capa atualizada com sucesso!")
                }

                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Fazendo upload da imagem de capa")
                }
            }
        }

    }

    private fun uploadImagemPerfil(uri: Uri) {

        lojaViewModel.uploadImagem(
            UploadStorage(
                ConstantesFirebase.STORAGE_LOJAS,
                "imagem_perfil",
                uri
            )
        ){ uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    exibirMensagem("Imagem de perfil atualizada com sucesso!")
                }

                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Fazendo upload da imagem de perfil")
                }
            }
        }



    }

    private fun inicializarEventosClique() {
        with(binding){
            btnLojaVoltar.setOnClickListener {
                navegarPara(HomeActivity::class.java)
            }
            btnSelecionarImagemCapa.setOnClickListener {
                selecionarImagemCapa.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            }
            btnSelecionarImagemPerfil.setOnClickListener {
                selecionarImagemPerfil.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            }
            btnAtualizar.setOnClickListener { view ->

                view.esconderTeclado()

                //Remover Focus
                editNomeLoja.clearFocus()
                editRazaoSocialLoja.clearFocus()
                editCnpjLoja.clearFocus()
                editSobreLoja.clearFocus()
                editTelefoneLoja.clearFocus()

                val nome = editNomeLoja.text.toString()
                val razaoSocial = editRazaoSocialLoja.text.toString()
                val cnpj = editCnpjLoja.text.toString()
                val sobre = editSobreLoja.text.toString()
                val telefone = editTelefoneLoja.text.toString()

                var idCategoria = ""
                var categoria   = ""
                val posicaoSelecionada = spinnerCategoriaLoja.selectedItemPosition
                if( posicaoSelecionada > 0 ){
                    val categoriaSelecionada = listaCategorias[ posicaoSelecionada -1 ]
                    idCategoria = categoriaSelecionada.id
                    categoria = categoriaSelecionada.nome
                }

                val loja = Loja(
                    "", idCategoria, categoria,
                    nome, razaoSocial, cnpj,
                    sobre,telefone,
                )

                atualizarLoja( loja )
            }

        }
    }

    private fun atualizarLoja( loja: Loja ) {

        lojaViewModel.atualizarLoja( loja ){ uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    exibirMensagem("Dados atualizados com sucesso")
                }
                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Atualizando dados da loja")
                }
            }
        }
    }


    private fun inicializarObservaveis() {

    }

}