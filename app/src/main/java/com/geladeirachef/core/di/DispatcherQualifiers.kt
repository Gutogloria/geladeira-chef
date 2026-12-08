package com.geladeirachef.core.di

import javax.inject.Qualifier

/** Dispatcher para trabalho de entrada e saída: rede, disco, leitura da foto. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

/** Dispatcher para trabalho de CPU, como reduzir e comprimir a foto. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher
