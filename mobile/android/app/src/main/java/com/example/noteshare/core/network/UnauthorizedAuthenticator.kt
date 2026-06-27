package com.example.noteshare.core.network

import com.example.noteshare.core.storage.TokenStorage
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Chamado pelo OkHttp quando o servidor responde 401.
 * Limpa o token; o tokenFlow vira null e o RootNavGraph cai sozinho para o AuthGraph.
 *
 * Retornar null = "desisto, não tentar de novo" — o erro 401 segue até a chamada original
 * e o ViewModel pode mostrar mensagem se quiser.
 */
@Singleton
class UnauthorizedAuthenticator @Inject constructor(
    private val tokenStorage: TokenStorage
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        runBlocking { tokenStorage.clear() }
        return null
    }
}
