package com.zenovafy.app.data

import com.zenovafy.app.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder

/** JioSaavn catalog + streaming resolver (search powered, no API key required). */
class SaavnApi(private val client: OkHttpClient) {

    suspend fun search(query: String, limit: Int = 30): List<Song> = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8").replace("+", "%20")
        val url = "https://www.jiosaavn.com/api.php?__call=search.getResults" +
            "&q=$encoded&_format=json&_marker=0&api_version=4&ctx=wap6dot0&n=$limit&p=1"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", BROWSER_UA)
            .header("Accept", "application/json, text/plain, */*")
            .header("Referer", "https://www.jiosaavn.com/")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("Music catalog returned HTTP ${response.code}")
            val body = response.body?.string().orEmpty()
            SaavnParser.parseSearch(body)
        }
    }

    companion object {
        const val BROWSER_UA =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
    }
}
