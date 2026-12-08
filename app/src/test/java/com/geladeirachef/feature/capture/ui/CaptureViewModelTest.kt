package com.geladeirachef.feature.capture.ui

import androidx.lifecycle.SavedStateHandle
import com.geladeirachef.feature.capture.domain.PhotoStorage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CaptureViewModelTest {

    private class FakePhotoStorage : PhotoStorage {
        var created = 0
        override fun createCaptureUri(): String = "content://fotos/${++created}"
    }

    private val storage = FakePhotoStorage()
    private val savedStateHandle = SavedStateHandle()
    private fun viewModel() = CaptureViewModel(savedStateHandle, storage)

    @Test
    fun tirarFotoPedeACameraComUmDestinoNovo() {
        val viewModel = viewModel()

        viewModel.onTakePhotoClick()

        assertEquals("content://fotos/1", viewModel.uiState.value.cameraRequest)
        viewModel.onCameraRequestHandled()
        assertNull(viewModel.uiState.value.cameraRequest)
    }

    @Test
    fun fotoTiradaSegueParaAAnalise() {
        val viewModel = viewModel()
        viewModel.onTakePhotoClick()
        viewModel.onCameraRequestHandled()

        viewModel.onPhotoCaptured(success = true)

        assertEquals("content://fotos/1", viewModel.uiState.value.selectedPhoto)
        viewModel.onPhotoSelectionHandled()
        assertNull(viewModel.uiState.value.selectedPhoto)
    }

    @Test
    fun cameraCanceladaNaoNavega() {
        val viewModel = viewModel()
        viewModel.onTakePhotoClick()

        viewModel.onPhotoCaptured(success = false)

        assertNull(viewModel.uiState.value.selectedPhoto)
    }

    @Test
    fun fotoPendenteSobreviveAMorteDoProcesso() {
        viewModel().onTakePhotoClick()

        // Nova instância com o mesmo SavedStateHandle, como depois de o sistema matar o processo.
        val restored = viewModel()
        restored.onPhotoCaptured(success = true)

        assertEquals("content://fotos/1", restored.uiState.value.selectedPhoto)
    }

    @Test
    fun galeriaSegueParaAAnaliseECancelarNaoFazNada() {
        val viewModel = viewModel()

        viewModel.onGalleryPhotoPicked(null)
        assertNull(viewModel.uiState.value.selectedPhoto)

        viewModel.onGalleryPhotoPicked("content://media/picker/7")
        assertEquals("content://media/picker/7", viewModel.uiState.value.selectedPhoto)
    }

    @Test
    fun semAppDeCameraMostraAviso() {
        val viewModel = viewModel()
        viewModel.onTakePhotoClick()

        viewModel.onCameraUnavailable()
        assertTrue(viewModel.uiState.value.showCameraUnavailable)
        viewModel.onCameraUnavailableShown()
        assertFalse(viewModel.uiState.value.showCameraUnavailable)

        viewModel.onPhotoCaptured(success = true)
        assertNull("Nenhuma foto pendente depois do aviso", viewModel.uiState.value.selectedPhoto)
    }
}
