package com.nusadataindonesia.ucp2_pam.data

import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.data.model.Hewan
import com.nusadataindonesia.ucp2_pam.data.model.HewanField
import com.nusadataindonesia.ucp2_pam.data.model.HewanInput
import com.nusadataindonesia.ucp2_pam.data.model.LoginSession
import com.nusadataindonesia.ucp2_pam.data.model.RegisterField
import com.nusadataindonesia.ucp2_pam.data.model.RegisteredAccount
import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import com.nusadataindonesia.ucp2_pam.domain.RegisterValidator
import com.nusadataindonesia.ucp2_pam.domain.TernakFormatters
import java.io.IOException
import java.math.BigDecimal
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject

/**
 * Klien REST untuk kontrak /api/v1. Base URL berasal dari build config,
 * misalnya http://127.0.0.1:3000/ saat memakai ADB reverse pada Xiaomi USB.
 */
class ApiHewanRepository(
    baseUrl: String,
    private val sessionManager: SessionManager,
    private val client: OkHttpClient = defaultClient(),
) : HewanRepository {

    private val root = baseUrl.trim().toHttpUrlOrNull()
        ?.takeIf { it.query == null && it.fragment == null }
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    override suspend fun login(email: String, password: String): DataResult<LoginSession> =
        withContext(Dispatchers.IO) {
            val url = endpoint("auth/login") ?: return@withContext unavailable()
            val payload = JSONObject()
                .put("email", email.trim())
                .put("password", password)
            val request = Request.Builder()
                .url(url)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()
            try {
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    when {
                        response.isSuccessful -> parseLogin(body, email)
                        response.code == 401 || response.code == 403 ->
                            DataResult.Failure(FailureKind.INVALID_CREDENTIALS)
                        else -> DataResult.Failure(FailureKind.SERVER)
                    }
                }
            } catch (exception: IOException) {
                DataResult.Failure(FailureKind.NETWORK)
            } catch (exception: Exception) {
                if (exception is kotlinx.coroutines.CancellationException) throw exception
                DataResult.Failure(FailureKind.SERVER)
            }
        }

    override suspend fun register(
        username: String,
        email: String,
        password: String,
    ): DataResult<RegisteredAccount> = withContext(Dispatchers.IO) {
        val url = endpoint("auth/register") ?: return@withContext unavailable()
        val normalizedUsername = RegisterValidator.normalizeUsername(username)
        val normalizedEmail = RegisterValidator.normalizeEmail(email)
        val payload = JSONObject()
            .put("username", normalizedUsername)
            .put("email", normalizedEmail)
            .put("password", password)
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                when {
                    response.isSuccessful ->
                        parseRegistered(body, normalizedUsername, normalizedEmail)
                    response.code == 400 -> DataResult.Failure(
                        kind = FailureKind.VALIDATION,
                        fieldErrors = parseFieldErrors(body),
                    )
                    response.code == 409 -> DataResult.Failure(FailureKind.DUPLICATE)
                    else -> DataResult.Failure(FailureKind.SERVER)
                }
            }
        } catch (exception: IOException) {
            DataResult.Failure(FailureKind.NETWORK)
        } catch (exception: Exception) {
            if (exception is kotlinx.coroutines.CancellationException) throw exception
            DataResult.Failure(FailureKind.SERVER)
        }
    }

    override suspend fun getDaftar(): DataResult<List<Hewan>> = withContext(Dispatchers.IO) {
        val url = endpoint("hewan") ?: return@withContext unavailable()
        val request = authorizedRequest(url) ?: return@withContext unauthorized()
        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) return@use failure(response)
                val items = parseList(body)
                    ?: return@use DataResult.Failure(FailureKind.SERVER)
                DataResult.Success(items)
            }
        } catch (exception: IOException) {
            DataResult.Failure(FailureKind.NETWORK)
        } catch (exception: Exception) {
            if (exception is kotlinx.coroutines.CancellationException) throw exception
            DataResult.Failure(FailureKind.SERVER)
        }
    }

    override suspend fun getDetail(id: String): DataResult<Hewan> = withContext(Dispatchers.IO) {
        val url = endpoint("hewan/${pathSegment(id)}") ?: return@withContext unavailable()
        val request = authorizedRequest(url) ?: return@withContext unauthorized()
        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) return@use failure(response)
                val hewan = parseDetail(body)
                    ?: return@use DataResult.Failure(FailureKind.NOT_FOUND)
                DataResult.Success(hewan)
            }
        } catch (exception: IOException) {
            DataResult.Failure(FailureKind.NETWORK)
        } catch (exception: Exception) {
            if (exception is kotlinx.coroutines.CancellationException) throw exception
            DataResult.Failure(FailureKind.SERVER)
        }
    }

    override suspend fun tambah(input: HewanInput): DataResult<Unit> = withContext(Dispatchers.IO) {
        val url = endpoint("hewan") ?: return@withContext unavailable()
        val body = inputPayload(input).toString().toRequestBody(jsonMediaType)
        val request = authorizedRequest(url, postBody = body) ?: return@withContext unauthorized()
        mutate(request)
    }

    override suspend fun ubah(id: String, input: HewanInput): DataResult<Unit> =
        withContext(Dispatchers.IO) {
            val url = endpoint("hewan/${pathSegment(id)}") ?: return@withContext unavailable()
            val body = inputPayload(input).toString().toRequestBody(jsonMediaType)
            val request = authorizedRequest(url, putBody = body)
                ?: return@withContext unauthorized()
            mutate(request)
        }

    override suspend fun hapus(id: String): DataResult<Unit> = withContext(Dispatchers.IO) {
        val url = endpoint("hewan/${pathSegment(id)}") ?: return@withContext unavailable()
        val request = authorizedRequest(url, delete = true)
            ?: return@withContext unauthorized()
        mutate(request)
    }

    private fun mutate(request: Request): DataResult<Unit> {
        return try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                when {
                    response.isSuccessful -> DataResult.Success(Unit)
                    response.code == 400 -> DataResult.Failure(
                        kind = FailureKind.VALIDATION,
                        hewanFieldErrors = parseHewanFieldErrors(body),
                    )
                    else -> failure(response)
                }
            }
        } catch (exception: IOException) {
            DataResult.Failure(FailureKind.NETWORK)
        } catch (exception: Exception) {
            if (exception is kotlinx.coroutines.CancellationException) throw exception
            DataResult.Failure(FailureKind.SERVER)
        }
    }

    private fun authorizedRequest(
        url: HttpUrl,
        postBody: okhttp3.RequestBody? = null,
        putBody: okhttp3.RequestBody? = null,
        delete: Boolean = false,
    ): Request? {
        val token = sessionManager.token ?: return null
        val builder = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $token")
            .header("Accept", "application/json")
        when {
            postBody != null -> builder.post(postBody)
            putBody != null -> builder.put(putBody)
            delete -> builder.delete()
            else -> builder.get()
        }
        return builder.build()
    }

    private fun failure(response: Response): DataResult.Failure {
        if (response.code == 401 || response.code == 403) {
            sessionManager.expire()
            return DataResult.Failure(FailureKind.UNAUTHORIZED)
        }
        val kind = when (response.code) {
            404 -> FailureKind.NOT_FOUND
            else -> FailureKind.SERVER
        }
        return DataResult.Failure(kind)
    }

    private fun unauthorized(): DataResult.Failure {
        sessionManager.expire()
        return DataResult.Failure(FailureKind.UNAUTHORIZED)
    }

    private fun unavailable(): DataResult.Failure =
        DataResult.Failure(FailureKind.UNAVAILABLE)

    private fun endpoint(path: String): HttpUrl? = root?.newBuilder()
        ?.addPathSegments("api/v1")
        ?.addEncodedPathSegments(path)
        ?.build()

    private fun pathSegment(value: String): String =
        URLEncoder.encode(value, Charsets.UTF_8.name()).replace("+", "%20")

    private fun inputPayload(input: HewanInput): JSONObject = JSONObject()
        .put("nama", input.nama)
        .put("jenis", input.jenis)
        .put("harga", input.harga)
        .put("status", input.status.wireValue)
        .put(
            "tanggal_lahir",
            input.tanggalLahir?.let(TernakFormatters::toApiDate) ?: JSONObject.NULL,
        )

    private fun parseRegistered(
        body: String,
        fallbackUsername: String,
        fallbackEmail: String,
    ): DataResult<RegisteredAccount> {
        val json = runCatching { JSONObject(body) }.getOrNull()
        val data = json?.optJSONObject("data") ?: json
        val id = data?.opt("id")
            ?.toString()
            ?.takeIf { it.isNotBlank() && it != "null" }
            .orEmpty()
        val username = data?.optString("username")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: fallbackUsername
        val email = data?.optString("email")
            ?.trim()
            ?.lowercase(Locale.ROOT)
            ?.takeIf { it.isNotEmpty() }
            ?: fallbackEmail
        return DataResult.Success(
            RegisteredAccount(id = id, username = username, email = email),
        )
    }

    private fun parseFieldErrors(body: String): Map<RegisterField, String> {
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return emptyMap()
        val errors = json.optJSONArray("errors") ?: return emptyMap()
        val result = LinkedHashMap<RegisterField, String>()
        for (index in 0 until errors.length()) {
            val item = errors.optJSONObject(index) ?: continue
            val field = registerField(item.optString("field")) ?: continue
            result[field] = item.optString("message").trim()
        }
        return result
    }

    private fun registerField(raw: String): RegisterField? = when (raw.trim().lowercase(Locale.ROOT)) {
        "username" -> RegisterField.USERNAME
        "email" -> RegisterField.EMAIL
        "password" -> RegisterField.PASSWORD
        "confirmation", "confirmpassword", "password_confirmation", "passwordconfirmation" ->
            RegisterField.CONFIRMATION
        else -> null
    }

    private fun parseHewanFieldErrors(body: String): Map<HewanField, String> {
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return emptyMap()
        val errors = json.optJSONArray("errors") ?: return emptyMap()
        val result = LinkedHashMap<HewanField, String>()
        for (index in 0 until errors.length()) {
            val item = errors.optJSONObject(index) ?: continue
            val field = hewanField(item.optString("field")) ?: continue
            result[field] = item.optString("message").trim()
        }
        return result
    }

    private fun hewanField(raw: String): HewanField? = when (raw.trim().lowercase(Locale.ROOT)) {
        "tanggal_lahir", "tanggallahir", "tanggal lahir" -> HewanField.TANGGAL_LAHIR
        else -> null
    }

    private fun parseLogin(body: String, fallbackEmail: String): DataResult<LoginSession> {
        val json = runCatching { JSONObject(body) }.getOrNull()
            ?: return DataResult.Failure(FailureKind.SERVER)
        val token = json.optString("token").trim()
        if (token.isEmpty()) return DataResult.Failure(FailureKind.SERVER)
        val user = json.optJSONObject("user")
        val email = user?.optString("email")?.takeIf { it.isNotBlank() } ?: fallbackEmail.trim()
        return DataResult.Success(LoginSession(token = token, email = email))
    }

    private fun parseList(body: String): List<Hewan>? {
        val array = runCatching {
            val trimmed = body.trim()
            when {
                trimmed.startsWith("[") -> JSONArray(trimmed)
                else -> {
                    val json = JSONObject(trimmed)
                    json.optJSONArray("data")
                        ?: json.optJSONArray("hewan")
                        ?: json.optJSONArray("items")
                        ?: json.optJSONObject("data")?.optJSONArray("hewan")
                        ?: json.optJSONObject("data")?.optJSONArray("rows")
                }
            }
        }.getOrNull() ?: return null
        val result = ArrayList<Hewan>(array.length())
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            parseHewan(item)?.let(result::add)
        }
        return result
    }

    private fun parseDetail(body: String): Hewan? {
        val trimmed = body.trim()
        if (trimmed.startsWith("[")) {
            val array = runCatching { JSONArray(trimmed) }.getOrNull() ?: return null
            return array.optJSONObject(0)?.let(::parseHewan)
        }
        val json = runCatching { JSONObject(trimmed) }.getOrNull() ?: return null
        val data = json.optJSONObject("data")
        val hewan = data?.optJSONObject("hewan")
            ?: data
            ?: json.optJSONObject("hewan")
            ?: json
        return parseHewan(hewan)
    }

    private fun parseHewan(json: JSONObject): Hewan? {
        val id = json.opt("id")?.toString()?.takeIf { it.isNotBlank() && it != "null" }
            ?: return null
        val nama = json.optString("nama").trim().takeIf { it.isNotEmpty() } ?: return null
        val jenis = json.optString("jenis").trim().takeIf { it.isNotEmpty() } ?: return null
        val harga = parseHarga(json.opt("harga")) ?: return null
        val status = StatusTernak.fromWire(json.optString("status"))
        val tanggal = if (json.isNull("tanggal_lahir")) {
            null
        } else {
            TernakFormatters.parseApiDate(json.optString("tanggal_lahir"))
        }
        return Hewan(
            id = id,
            nama = nama,
            jenis = jenis,
            harga = harga,
            status = status,
            tanggalLahir = tanggal,
        )
    }

    private fun parseHarga(value: Any?): Long? {
        val parsed = when (value) {
            null, JSONObject.NULL -> return null
            is Number -> value.toLong()
            is String -> runCatching { BigDecimal(value.trim()).toLong() }.getOrNull()
            else -> null
        }
        return parsed?.takeIf { it > 0L }
    }

    private companion object {
        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }
}
