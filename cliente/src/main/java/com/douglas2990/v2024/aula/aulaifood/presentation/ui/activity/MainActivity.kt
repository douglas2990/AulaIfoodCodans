package com.douglas2990.v2024.aula.aulaifood.presentation.ui.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.NavigationUI.setupActionBarWithNavController
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.douglas2990.v2024.aula.aulaifood.R
import com.douglas2990.v2024.aula.aulaifood.databinding.ActivityMainBinding

import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val binding by lazy{
        ActivityMainBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        inicializar()

    }

    private fun inicializar() {
        inicializarNavegacao()

    }

    private fun inicializarNavegacao() {

        val navHostFragment = supportFragmentManager
            .findFragmentById( R.id.fragmentContainerViewPrincipal ) as NavHostFragment


        NavigationUI.setupWithNavController(
            binding.bottomNavigationViewPrincipal,
            navHostFragment.navController

        )

    }


}

