package com.slakra.data.mapper.remote

/**
 * Base mapper interface to map data
 */
interface RemoteToModelMapper<R,M> {

    fun map(remote: R): M
}