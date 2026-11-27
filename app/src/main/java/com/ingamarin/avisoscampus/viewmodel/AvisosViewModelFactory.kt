package com.ingamarin.avisoscampus.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ingamarin.avisoscampus.data.AvisosRepositoryMemoria

/** [E] Crea el AvisosViewModel con su Repository. */
object AvisosViewModelFactory {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { AvisosViewModel(AvisosRepositoryMemoria()) }
    }
}
