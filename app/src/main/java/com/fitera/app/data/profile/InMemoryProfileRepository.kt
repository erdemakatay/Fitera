package com.fitera.app.data.profile

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class InMemoryProfileRepository @Inject constructor() : ProfileRepository {

    private val _name = MutableStateFlow<String?>(null)
    override val name: Flow<String?> = _name.asStateFlow()

    override suspend fun saveName(name: String) {
        _name.value = name
    }
}
