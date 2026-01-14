package com.douglas2990.v2024.aula.aulaifood.presentation.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.douglas2990.v2024.aula.aulaifood.R
import com.douglas2990.v2024.aula.aulaifood.databinding.ActivityLoginBinding
import com.douglas2990.v2024.aula.aulaifood.domain.model.Usuario
import com.douglas2990.v2024.aula.aulaifood.presentation.viewmodel.AutenticacaoViewModel
import com.douglas2990.v2024.aula.core.AlertaCarregamento
import com.douglas2990.v2024.aula.core.UIstatus
import com.douglas2990.v2024.aula.core.esconderTeclado
import com.douglas2990.v2024.aula.core.exibirMensagem
import com.douglas2990.v2024.aula.core.navegarPara
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityLoginBinding.inflate(layoutInflater)
    }

    private val alertaCarregamento by lazy{
        AlertaCarregamento(this)
    }

    private val autenticacaoViewModel: AutenticacaoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        //Thread.sleep(3000)
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition{
            //verificar usuario logado
            val usuarioLogado = autenticacaoViewModel.verificarUsuarioLogado()
            if ( usuarioLogado ) {
                navegarPara( MainActivity::class.java )
            }
            false
        }

        super.onCreate(savedInstanceState)
        //enableEdgeToEdge()
        setContentView(binding.root)
        inicializar()
        FirebaseAuth.getInstance().signOut()
    }

    private fun inicializar() {
        inicializarEventoClique()
        inicializarObservaveis()
    }

    override fun onStart() {
        super.onStart()
        autenticacaoViewModel.verificarUsuarioLogado()
    }

    fun navegarPrincipal(){
        startActivity(
            Intent(this, MainActivity::class.java)
        )
    }

    private fun inicializarObservaveis() {

        autenticacaoViewModel.carregando.observe(this){carregando ->
            if (carregando){
                alertaCarregamento.exibir("Efetuando login!")

            }else{
                alertaCarregamento.fechar()
            }

        }

        /*
        autenticacaoViewModel.usuarioEstaLogado.observe(this){usuarioEstaLogado ->
            if (usuarioEstaLogado){
                navegarPrincipal()
            }

        }
         */



        autenticacaoViewModel.resultadoValidacao
            .observe(this){resultadoValidacao ->
                with( binding ){

                    editLoginEmail.error =
                        if (resultadoValidacao.email) null else getString(R.string.erro_cadastro_email)

                    editLoginSenha.error =
                        if (resultadoValidacao.senha) null else getString(R.string.erro_cadastro_senha)

                }
            }
    }

    private fun inicializarEventoClique() {
        with( binding ){
            textCadastro.setOnClickListener {
                startActivity(
                    Intent(applicationContext, CadastroActivity::class.java)
                )
            }

            //editLoginEmail.requestFocus()

            btnLogin.setOnClickListener {view ->

                view.esconderTeclado()

                editLoginEmail.clearFocus()
                editLoginSenha.clearFocus()

                val email = editLoginEmail.text.toString()
                val senha = editLoginSenha.text.toString()
                val usuario = Usuario(
                    email, senha
                )
                autenticacaoViewModel.logarUsuario( usuario ){ uiStatus ->
                    when( uiStatus ){
                        is UIstatus.Sucesso -> {
                            navegarPara( MainActivity::class.java )
                        }
                        is UIstatus.Erro ->{
                            exibirMensagem( uiStatus.erro)
                        }
                        is UIstatus.Carregando -> {

                        }
                    }
                }
            }
        }
    }
}