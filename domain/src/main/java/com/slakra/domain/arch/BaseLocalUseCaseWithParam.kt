package com.slakra.domain.arch

import kotlinx.coroutines.flow.Flow

/**
 * Base param useCase interface to be implemented by all
 * app use cases for local operations
 */
interface BaseLocalUseCaseWithParam<P,T> {

    fun execute(param: P): Flow<T>
}