package com.geladeirachef.feature.capture.domain

/** Onde a câmera do aparelho grava a foto tirada pelo usuário. */
interface PhotoStorage {
    /** Cria um destino novo para a próxima foto e devolve a URI (`content://`) como texto. */
    fun createCaptureUri(): String
}
