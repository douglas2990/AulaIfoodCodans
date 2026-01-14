package com.douglas2990.v2024.aula.loja.presentation.ui.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.douglas2990.v2024.aula.core.AlertaCarregamento
import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.core.esconderTeclado
import com.douglas2990.v2024.aula.core.exibirMensagem
import com.douglas2990.v2024.aula.core.navegarPara
import com.douglas2990.v2024.aula.loja.R
import com.douglas2990.v2024.aula.loja.databinding.ActivityCadastroBinding
import com.douglas2990.v2024.aula.loja.domain.model.Usuario
import com.douglas2990.v2024.aula.loja.presentation.viewmodel.AutenticacaoViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CadastroActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityCadastroBinding.inflate( layoutInflater )
    }
    private val alertaCarregamento by lazy {
        AlertaCarregamento(this)
    }
    private val autenticacaoViewModel: AutenticacaoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView( binding.root )
        inicializar()
    }

    private fun inicializar() {
        inicializarToolbar()
        inicializarEventosClique()
        inicializarObservaveis()
    }

    private fun inicializarObservaveis() {

        autenticacaoViewModel.carregando.observe(this){ carregando ->
            if( carregando ){
                alertaCarregamento.exibir("Fazendo seu cadastro!")
            }else{
                alertaCarregamento.fechar()
            }
        }

        autenticacaoViewModel.resultadoValidacao
            .observe(this){ resultadoValidacao ->
                with( binding ){

                    editCadastroNome.error =
                        if(resultadoValidacao.nome) null else getString(R.string.erro_cadastro_nome)

                    editCadastroEmail.error =
                        if(resultadoValidacao.email) null else getString(R.string.erro_cadastro_email)

                    editCadastroSenha.error =
                        if(resultadoValidacao.senha) null else getString(R.string.erro_cadastro_senha)

                    editCadastroTelefone.error =
                        if(resultadoValidacao.telefone) null else getString(R.string.erro_cadastro_telefone)

                }
            }

    }

    private fun inicializarEventosClique() {
        with( binding ){
            btnCadastrar.setOnClickListener { view ->

                view.esconderTeclado()

                //Remover Focus
                editCadastroNome.clearFocus()
                editCadastroEmail.clearFocus()
                editCadastroSenha.clearFocus()
                editCadastroTelefone.clearFocus()

                val nome = editCadastroNome.text.toString()
                val email = editCadastroEmail.text.toString()
                val senha = editCadastroSenha.text.toString()
                val telefone = editCadastroTelefone.text.toString()

                val usuario = Usuario(
                    email, senha, nome, telefone
                )
                autenticacaoViewModel.cadastrarUsuario( usuario ){ uiStatus ->
                    when( uiStatus ){
                        is UIstatus.Sucesso -> {
                            navegarPara( HomeActivity::class.java )
                        }
                        is UIstatus.Erro -> {
                            exibirMensagem( uiStatus.erro )
                        }
                        is UIstatus.Carregando -> {}
                    }
                }

            }
        }
    }

    private fun inicializarToolbar() {
        val toolbar = binding.includeTbPrincipal.tbPrincipalLoja
        setSupportActionBar( toolbar )

        supportActionBar?.apply {
            title = "Cadastro de Loja"
            setDisplayHomeAsUpEnabled(true)
        }

    }

}