package com.douglas2990.v2024.aula.aulaifood.presentation.ui.fragment

import android.Manifest
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.douglas2990.v2024.aula.aulaifood.R
import com.douglas2990.v2024.aula.aulaifood.databinding.FragmentPedidosBinding
import com.douglas2990.v2024.aula.aulaifood.databinding.FragmentPerfilBinding
import com.douglas2990.v2024.aula.aulaifood.domain.model.UploadStorage
import com.douglas2990.v2024.aula.aulaifood.domain.model.Usuario
import com.douglas2990.v2024.aula.aulaifood.presentation.ui.activity.LoginActivity
import com.douglas2990.v2024.aula.aulaifood.presentation.viewmodel.AutenticacaoViewModel
import com.douglas2990.v2024.aula.core.AlertaCarregamento
import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.core.exibirMensagem
import com.douglas2990.v2024.aula.core.navegarPara
import com.douglas2990.v2024.aula.core.util.ConstantesFirebase
import com.google.firebase.auth.FirebaseAuth
import com.permissionx.guolindev.PermissionX
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PerfilFragment : Fragment() {

    private lateinit var binding: FragmentPerfilBinding
    private val autenticacaoViewModel: AutenticacaoViewModel by viewModels()
    private val alertaCarregamento by lazy {
        AlertaCarregamento( requireContext() )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = FragmentPerfilBinding.inflate(
            inflater,
            container,
            false
        )
        solicitarPermissoes()
        inicializarEventosClique()
        return binding.root

    }

    private val selecionarImagemPerfil = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ){ uri ->
        if( uri != null ){
            binding.imagePerfil.setImageURI( uri )
            uploadImagemPerfil( uri )
        }
    }

    private fun uploadImagemPerfil( uri: Uri ) {
        val idUsuario = autenticacaoViewModel.recuperarIdUsuarioLogado()
        autenticacaoViewModel.uploadImagem(
            UploadStorage(
                ConstantesFirebase.STORAGE_USUARIOS,
                idUsuario,
                uri
            )
        ){ uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    activity?.exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    activity?.exibirMensagem("Imagem atualizada com sucesso!")
                }
                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Fazendo upload da imagem de perfil")
                }
            }
        }
    }

    private fun inicializarEventosClique() {
        with( binding ){

            btnSalvarPerfil.setOnClickListener {
                atualizarDadosPerfilUsuario()
            }

            btnAlterarImagemPerfil.setOnClickListener {
                selecionarImagemPerfil.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            }

            btnDeslogar.setOnClickListener {
                autenticacaoViewModel.deslogarUsuario()
                activity?.navegarPara( LoginActivity::class.java )
            }

        }
    }

    private fun atualizarDadosPerfilUsuario() {
        val nomePerfil = binding.editNomePerfil.text.toString()
        if( nomePerfil.isNotEmpty() ){
            autenticacaoViewModel.atualizarUsuario(
                Usuario( nome = nomePerfil )
            ){ uiStatus ->
                when( uiStatus ){
                    is UIstatus.Sucesso -> {
                        alertaCarregamento.fechar()
                        activity?.exibirMensagem("Dados atualizados com sucesso!")
                    }
                    is UIstatus.Erro -> {
                        alertaCarregamento.fechar()
                        activity?.exibirMensagem( uiStatus.erro )
                    }
                    is UIstatus.Carregando -> {
                        alertaCarregamento.exibir("Atualizando dados")
                    }
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        exibirDadosUsuario()
    }

    private fun exibirDadosUsuario() {
        autenticacaoViewModel.recuperarDadosUsuarioLogado { uiStatus ->
            when( uiStatus ){
                is UIstatus.Erro -> {
                    alertaCarregamento.fechar()
                    activity?.exibirMensagem( uiStatus.erro )
                }
                is UIstatus.Sucesso -> {
                    alertaCarregamento.fechar()
                    val usuario = uiStatus.dados
                    exibirDados( usuario )
                }
                is UIstatus.Carregando -> {
                    alertaCarregamento.exibir("Carregando dados do perfil")
                }
            }
        }
    }

    private fun exibirDados( usuario: Usuario) {

        if( usuario.urlPerfil.isNotEmpty() ){
            Picasso.get()
                .load( usuario.urlPerfil )
                .into( binding.imagePerfil )
        }

        if( usuario.nome.isNotEmpty() ){
            binding.editNomePerfil.setText( usuario.nome )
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
                    "As permissões são necessárias para configurar imagem para o perfil",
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
                    activity?.exibirMensagem("Permisões negadas, não é possível configurar imagem de perfil")
                }
            }

    }

}