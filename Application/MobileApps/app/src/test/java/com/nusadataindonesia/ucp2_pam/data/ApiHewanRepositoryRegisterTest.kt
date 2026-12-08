package com.nusadataindonesia.ucp2_pam.data

import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.data.model.RegisterField
import com.nusadataindonesia.ucp2_pam.testutil.MemorySessionStore
import java.io.IOException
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiHewanRepositoryRegisterTest {

    @Test
    fun `201 posts trimmed lowercase payload without confirmation and starts no session`() = runBlocking {
        val store = MemorySessionStore()
        val manager = SessionManager(store)
        val client = client { request ->
            assertEquals("POST", request.method)
            assertEquals("/api/v1/auth/register", request.url.encodedPath)
            assertNull(request.header("Authorization"))
            assertEquals("application/json", request.header("Accept"))

            val payload = request.body?.let { body ->
                val buffer = Buffer()
                body.writeTo(buffer)
                JSONObject(buffer.readUtf8())
            } ?: error("payload is missing")
            assertEquals(3, payload.length())
            assertEquals("PetugasBaru", payload.getString("username"))
            assertEquals("baru@example.invalid", payload.getString("email"))
            assertEquals("  rahasia  ", payload.getString("password"))
            assertFalse(payload.has("confirmation"))

            response(
                request = request,
                code = 201,
                body = """
                    {"message":"Registrasi Berhasil","data":{"id":7,
                    "username":"PetugasBaru","email":"baru@example.invalid"}}
                """.trimIndent(),
            )
        }
        val repository = ApiHewanRepository("http://127.0.0.1:3087/", manager, client)

        val result = repository.register(
            username = "  PetugasBaru ",
            email = " BARU@Example.invalid ",
            password = "  rahasia  ",
        )

        assertEquals(
            DataResult.Success(
                com.nusadataindonesia.ucp2_pam.data.model.RegisteredAccount(
                    id = "7",
                    username = "PetugasBaru",
                    email = "baru@example.invalid",
                ),
            ),
            result,
        )
        assertNull(manager.token)
        assertNull(store.stored)
    }

    @Test
    fun `400 maps server field violations per field`() = runBlocking {
        val repository = repository { request ->
            response(
                request = request,
                code = 400,
                body = """
                    {"success":false,"message":"Data yang dikirim tidak valid",
                    "errors":[{"field":"email","message":"Format email salah"},
                    {"field":"password","message":"Kata sandi minimal 8 karakter"}]}
                """.trimIndent(),
            )
        }

        val result = repository.register("petugasbaru", "salah", "pendek")

        require(result is DataResult.Failure)
        assertEquals(FailureKind.VALIDATION, result.kind)
        assertEquals(
            mapOf(
                RegisterField.EMAIL to "Format email salah",
                RegisterField.PASSWORD to "Kata sandi minimal 8 karakter",
            ),
            result.fieldErrors,
        )
    }

    @Test
    fun `400 body violation without a form field becomes general validation`() = runBlocking {
        val repository = repository { request ->
            response(
                request = request,
                code = 400,
                body = """
                    {"success":false,"message":"Body JSON tidak valid",
                    "errors":[{"field":"body","message":"Body JSON tidak valid"}]}
                """.trimIndent(),
            )
        }

        val result = repository.register("PetugasBaru", "baru@example.invalid", "rahasia123")

        require(result is DataResult.Failure)
        assertEquals(FailureKind.VALIDATION, result.kind)
        assertTrue(result.fieldErrors.isEmpty())
    }

    @Test
    fun `409 reports duplicate account without starting a session`() = runBlocking {
        val store = MemorySessionStore()
        val manager = SessionManager(store)
        val client = client { request ->
            response(
                request = request,
                code = 409,
                body = """
                    {"success":false,"message":"Email atau username sudah digunakan"}
                """.trimIndent(),
            )
        }
        val repository = ApiHewanRepository("http://127.0.0.1:3087/", manager, client)

        val result = repository.register(
            username = "petugasbaru",
            email = "baru@example.invalid",
            password = "rahasia123",
        )

        assertEquals(DataResult.Failure(FailureKind.DUPLICATE), result)
        assertNull(manager.token)
        assertNull(store.stored)
    }

    @Test
    fun `5xx reports a server failure`() = runBlocking {
        val repository = repository { request ->
            response(request = request, code = 503, body = "")
        }

        assertEquals(
            DataResult.Failure(FailureKind.SERVER),
            repository.register("petugasbaru", "baru@example.invalid", "rahasia123"),
        )
    }

    @Test
    fun `connection failure reports network`() = runBlocking {
        val client = OkHttpClient.Builder()
            .addInterceptor { throw IOException("offline") }
            .build()
        val repository = ApiHewanRepository(
            baseUrl = "http://127.0.0.1:3087/",
            sessionManager = SessionManager(MemorySessionStore()),
            client = client,
        )

        assertEquals(
            DataResult.Failure(FailureKind.NETWORK),
            repository.register("petugasbaru", "baru@example.invalid", "rahasia123"),
        )
    }

    private fun repository(responder: (Request) -> Response) = ApiHewanRepository(
        baseUrl = "http://127.0.0.1:3087/",
        sessionManager = SessionManager(MemorySessionStore()),
        client = client(responder),
    )

    private fun client(responder: (Request) -> Response): OkHttpClient =
        OkHttpClient.Builder().addInterceptor { chain -> responder(chain.request()) }.build()

    private fun response(request: Request, code: Int, body: String): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("Test")
            .body(body.toResponseBody())
            .build()
}
