package com.fitera.app.data.profile

import kotlinx.coroutines.flow.Flow

interface ProfileRepository {

    val name: Flow<String?>

    suspend fun saveName(name: String)
}
