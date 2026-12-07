package com.slakra.data.di

import org.koin.core.context.loadKoinModules

/**
 * Function to load data layer dependencies
 */
fun loadDataModules() {
    loadKoinModules(
        listOf(
            retrofitModule,
            mapperModule,
            coroutineContextProviderModule,
            repositoryModule,
            dbModule
        )
    )
}