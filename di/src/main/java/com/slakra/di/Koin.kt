package com.slakra.di

import com.slakra.data.di.loadDataModules
import org.koin.core.context.loadKoinModules

/**
 * Function to load domain layer dependencies
 */
fun initKoin() {
    loadKoinModules(listOf(useCaseModule))
}

/**
 * Function to load data layer dependencies
 */
fun loadDataModules() {
    loadDataModules()
}