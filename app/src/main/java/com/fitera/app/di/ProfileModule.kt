package com.fitera.app.di

import com.fitera.app.data.profile.InMemoryProfileRepository
import com.fitera.app.data.profile.ProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProfileModule {

    @Binds
    @Singleton
    abstract fun bindProfileRepository(impl: InMemoryProfileRepository): ProfileRepository
}
