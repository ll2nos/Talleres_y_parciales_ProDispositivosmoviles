package com.sebastianllano.holocron.di

import com.sebastianllano.holocron.data.remote.RetrofitClient
import com.sebastianllano.holocron.data.repository.StarWarsDataSource
import com.sebastianllano.holocron.data.repository.StarWarsRepository

// dependencias de la app (sin hilt)
class AppContainer {
    val repository: StarWarsDataSource by lazy { StarWarsRepository(RetrofitClient.api) }
}
