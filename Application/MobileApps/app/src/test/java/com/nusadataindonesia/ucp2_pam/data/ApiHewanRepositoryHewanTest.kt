package com.nusadataindonesia.ucp2_pam.data

import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.data.model.HewanField
import com.nusadataindonesia.ucp2_pam.data.model.HewanInput
import com.nusadataindonesia.ucp2_pam.data.model.LoginSession
import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import com.nusadataindonesia.ucp2_pam.testutil.MemorySessionStore
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiHewanRepositoryHewanTest {

    @Test
    fun `create and update payload only contain the five animal fields`() = runBlocking {
        val manager = storedSession("token-a", "a@example.invalid")
        val payloads = mutableListOf<JSONObject>()
        val methods = mutableListOf<String>()
        val repository = ApiHewanRepository(
            baseUrl = "https://ternakku.invalid/",
            sessionManager = manager,
            client = clientReturning { request ->
                methods += request.method
                payloads += bodyJson(request)
                jsonResponse(request, code = 201, body = "{\"success\":true}")
            },
        )
        val input = HewanInput(
            nama = "Sapi Lembu",
            jenis = "Sapi",
            harga = 1_000_000L,
            status = StatusTernak.TERSEDIA,
            tanggalLahir = LocalDate.of(2024, 8, 12),
        )

        assertTrue(repository.tambah(input) is DataResult.Success)
        assertTrue(
            repository.ubah("7", input.copy(status = StatusTernak.TERJUAL)) is DataResult.Success,
        )

        assertEquals(listOf("POST", "PUT"), methods)
        payloads.forEach { payload ->
            val keys = mutableSetOf<String>()
            val iterator = payload.keys()
            while (iterator.hasNext()) keys += iterator.next()
            assertEquals(
                setOf("nama", "jenis", "harga", "status", "tanggal_lahir"),
                keys,
            )
            assertFalse(payload.has("account_id"))
            assertFalse(payload.has("owner"))
        }
        assertEquals("2024-08-12", payloads[0].getString("tanggal_lahir"))
        assertEquals("tersedia", payloads[0].getString("status"))
        assertEquals("terjual", payloads[1].getString("status"))
    }

    @Test
    fun `every animal request uses the active account token`() = runBlocking {
        val manager = storedSession("token-a", "a@example.invalid")
        val authorizationHeaders = mutableListOf<String?>()
        val repository = ApiHewanRepository(
            baseUrl = "https://ternakku.invalid/",
            sessionManager = manager,
            client = clientReturning { request ->
                authorizationHeaders += request.header("Authorization")
                jsonResponse(request, code = 200, body = "{\"data\":[]}")
            },
        )

        assertTrue(repository.getDaftar() is DataResult.Success)
        manager.onLoggedIn(LoginSession("token-b", "b@example.invalid"))
        assertTrue(repository.getDaftar() is DataResult.Success)

        assertEquals(listOf("Bearer token-a", "Bearer token-b"), authorizationHeaders)
    }

    @Test
    fun `400 with tanggal_lahir is mapped to the date field for add and edit`() = runBlocking {
        val manager = storedSession("token-a", "a@example.invalid")
        val errorBody = """
            {"success":false,"message":"Data yang dikirim tidak valid","errors":[
              {"field":"tanggal_lahir","message":"Tanggal lahir tidak boleh melewati hari ini"}
            ]}
        """.trimIndent()
        val repository = ApiHewanRepository(
            baseUrl = "https://ternakku.invalid/",
            sessionManager = manager,
            client = clientReturning { request ->
                jsonResponse(request, code = 400, body = errorBody)
            },
        )
        val expected = DataResult.Failure(
            kind = FailureKind.VALIDATION,
            hewanFieldErrors = mapOf(
                HewanField.TANGGAL_LAHIR to "Tanggal lahir tidak boleh melewati hari ini",
            ),
        )
        val input = HewanInput(
            nama = "Sapi Lembu",
            jenis = "Sapi",
            harga = 1_000_000L,
            status = StatusTernak.TERSEDIA,
            tanggalLahir = LocalDate.of(2024, 8, 12),
        )

        assertEquals(expected, repository.tambah(input))
        assertEquals(expected, repository.ubah("7", input))
        assertEquals("token-a", manager.token)
    }

    @Test
    fun `400 without a known field stays a general validation failure`() = runBlocking {
        val manager = storedSession("token-a", "a@example.invalid")
        val repository = ApiHewanRepository(
            baseUrl = "https://ternakku.invalid/",
            sessionManager = manager,
            client = clientReturning { request ->
                jsonResponse(
                    request,
                    code = 400,
                    body = """
                        {"success":false,"message":"Body JSON tidak valid","errors":[
                          {"field":"body","message":"Body JSON tidak valid"}
                        ]}
                    """.trimIndent(),
                )
            },
        )

        assertEquals(
            DataResult.Failure(FailureKind.VALIDATION),
            repository.tambah(
                HewanInput("Sapi", "Sapi", 1000L, StatusTernak.TERSEDIA, null),
            ),
        )
    }

    private fun storedSession(token: String, email: String) = SessionManager(
        MemorySessionStore(LoginSession(token = token, email = email)),
    )

    private fun clientReturning(handler: (Request) -> Response): OkHttpClient =
        OkHttpClient.Builder().addInterceptor { chain ->
            handler(chain.request())
        }.build()

    private fun jsonResponse(request: Request, code: Int, body: String): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("Test response")
            .body(body.toResponseBody())
            .build()

    private fun bodyJson(request: Request): JSONObject {
        val buffer = Buffer()
        request.body?.writeTo(buffer)
        return JSONObject(buffer.readUtf8())
    }
}
