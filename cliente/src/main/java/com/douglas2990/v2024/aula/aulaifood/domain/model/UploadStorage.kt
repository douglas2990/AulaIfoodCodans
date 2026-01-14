package com.douglas2990.v2024.aula.aulaifood.domain.model

import android.net.Uri

data class UploadStorage(
    val local: String,
    val nomeImagem: String,
    val uriImagem: Uri
)
