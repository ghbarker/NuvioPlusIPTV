package com.nuvio.tv.livetv.sports

import java.util.concurrent.TimeUnit
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response

/** Test build only, never for a pull request: asks a small server on the test computer for the games. */
internal object MadeUpGames : Interceptor {
    private val local = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    override fun intercept(chain: Interceptor.Chain): Response {
        val asked = chain.request()
        if (asked.url.host != "site.api.espn.com" && asked.url.host != "raw.githubusercontent.com") return chain.proceed(asked)
        val url = asked.url.newBuilder().scheme("http").host("127.0.0.1").port(8124).build()
        return local.newCall(asked.newBuilder().url(url).build()).execute()
    }
}
