package com.franckmbeutcha.interactiveflight.data.di

import com.franckmbeutcha.interactiveflight.data.repository.AirportRepositoryImpl
import com.franckmbeutcha.interactiveflight.domain.repository.AirportRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindAirportRepository(impl: AirportRepositoryImpl): AirportRepository
}