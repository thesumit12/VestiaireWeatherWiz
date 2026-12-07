package com.slakra.data.di

import com.slakra.common.utils.CoroutineContextProvider
import org.koin.dsl.module

/**
 * Koin module to provide Coroutine context dependencies
 */
internal val coroutineContextProviderModule = module {
    single { CoroutineContextProvider() }
}