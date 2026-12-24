package com.fitera.app.di

import com.fitera.app.data.onboarding.InMemoryOnboardingRepository
import com.fitera.app.data.onboarding.OnboardingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class OnboardingModule {

    @Binds
    @Singleton
    abstract fun bindOnboardingRepository(impl: InMemoryOnboardingRepository): OnboardingRepository
}
