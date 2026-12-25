package com.fitera.app.di

import com.fitera.app.data.today.InMemoryTodayRepository
import com.fitera.app.data.today.TodayRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TodayModule {

    @Binds
    @Singleton
    abstract fun bindTodayRepository(impl: InMemoryTodayRepository): TodayRepository
}
