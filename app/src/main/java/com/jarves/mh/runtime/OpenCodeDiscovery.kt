package com.jarves.mh.runtime

import java.io.File
import java.net.URL
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal object OpenCodeCredentials {
    private fun file(root: File): File {
        val target = File(root, "root/.local/share/opencode/auth.json")
        require(target.canonicalFile == File(root.canonicalFile, "root/.local/share/opencode/auth.json"))
        return target
    }

    private fun read(target: File) = if (target.exists()) JSONObject(target.readText()) else JSONObject()

    @Synchronized
    fun providers(root: File): List<String> {
        val data = read(file(root))
        return data.keys().asSequence().filter {
            data.optJSONObject(it)?.optString("type") in listOf("api", "oauth", "wellknown")
        }.sorted().toList()
    }

    @Synchronized
    fun add(root: File, provider: String, key: String) {
        require(provider.matches(Regex("[a-z0-9][a-z0-9_-]{0,99}")) && key.isNotBlank())
        val target = file(root)
        target.parentFile!!.mkdirs()
        val data = read(target)
        require(!data.has(provider))
        data.put(provider, JSONObject().put("type", "api").put("key", key))
        val temp = Files.createTempFile(target.parentFile!!.toPath(), ".login-", ".tmp")
        try {
            Files.write(temp, data.toString().toByteArray())
            Files.move(temp, target.toPath(), StandardCopyOption.ATOMIC_MOVE)
        } finally {
            Files.deleteIfExists(temp)
        }
    }
}

internal object OpenCodePrices {
    fun parse(data: JSONObject, models: List<String>) = models.associateWith { id ->
        val cost = data.optJSONObject(id.substringBefore('/'))?.optJSONObject("models")
            ?.optJSONObject(id.substringAfter('/'))?.optJSONObject("cost")
        fun rate(field: String) = (cost?.opt(field) as? Number)?.toDouble()
        val input = rate("input")
        val output = rate("output")
        if (listOfNotNull(input, output, rate("request"), rate("cache_read"), rate("cache_write"))
                .any { it.isFinite() && it > 0 }) OpenCodeModelCost.PAID
        else OpenCodeModelPricing.classifyFromRates(id, input, output)
    }

    suspend fun fetch(models: List<String>) = withContext(Dispatchers.IO) {
        val connection = URL("https://models.dev/api.json").openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = 8000
            connection.readTimeout = 12000
            connection.instanceFollowRedirects = false
            check(connection.responseCode == 200)
            connection.inputStream.bufferedReader().use { parse(JSONObject(it.readText()), models) }
        } finally {
            connection.disconnect()
        }
    }
}
