package com.douglas2990.v2024.aula.core

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast

fun View.esconderTeclado(){

    val inputMethodService = context.getSystemService(
        Context.INPUT_METHOD_SERVICE ) as InputMethodManager

    inputMethodService.hideSoftInputFromWindow(
        windowToken, 0
    )
    //inputMethodService.showSoftInput(this, 0)

}

fun Activity.exibirMensagem( texto: String ){
    Toast.makeText(this, texto, Toast.LENGTH_SHORT).show()
}

fun <T>Activity.navegarPara( destino: Class<T>,finalizar: Boolean = true ){
    startActivity(
        Intent(this, destino)
    )
    if (finalizar) finish()
}