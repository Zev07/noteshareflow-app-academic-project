package com.example.noteshare.core.storage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "auth_prefs")
private val KEY_TOKEN = stringPreferencesKey("jwt_token")

@Singleton
class TokenStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[KEY_TOKEN] }

    suspend fun get(): String? = tokenFlow.first()
    suspend fun save(token: String) { context.dataStore.edit { it[KEY_TOKEN] = token } }
    suspend fun clear() { context.dataStore.edit { it.remove(KEY_TOKEN) } }
}
