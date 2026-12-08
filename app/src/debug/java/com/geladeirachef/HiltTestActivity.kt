package com.geladeirachef

import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Activity vazia com Hilt, só no build de debug, para testes instrumentados que montam
 * composables com `hiltViewModel()` (ex.: o NavHost com um TestNavHostController).
 */
@AndroidEntryPoint
class HiltTestActivity : ComponentActivity()
