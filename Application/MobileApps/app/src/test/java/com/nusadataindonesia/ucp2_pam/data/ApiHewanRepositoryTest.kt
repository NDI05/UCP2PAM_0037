package com.nusadataindonesia.ucp2_pam.data

import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.data.model.HewanInput
import com.nusadataindonesia.ucp2_pam.data.model.LoginSession
import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test

class ApiHewanRepositoryTest {
    @Test
    fun `invalid base URL reports unavailable without clearing current session`() = runBlocking {
        val manager = storedSession()
        val unavailable = DataResult.Failure(FailureKind.UNAVAILABLE)
        val input = HewanInput("Ternak uji", "Sapi", 1000, StatusTernak.TERSEDIA, null)

        for (baseUrl in listOf("", "127.0.0.1:3087", "https://ternakku.invalid/?test=1")) {
            val repository = ApiHewanRepository(baseUrl, manager)

            assertEquals(unavailable, repository.login("test@example.invalid", "test"))
            assertEquals(
                unavailable,
                repository.register("petugasbaru", "test@example.invalid", "rahasia123"),
            )
            assertEquals(unavailable, repository.getDaftar())
            assertEquals(unavailable, repository.getDetail("1"))
            assertEquals(unavailable, repository.tambah(input))
            assertEquals(unavailable, repository.ubah("1", input))
            assertEquals(unavailable, repository.hapus("1"))
        }

        assertEquals("test-token", manager.token)
    }

    @Test
    fun `endpoint preserves the configured server path and encodes the item ID`() = runBlocking {
        val manager = storedSession()
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            assertEquals("/mobile/api/v1/hewan/a%2Fb", request.url.encodedPath)
            assertEquals("Bearer test-token", request.header("Authorization"))
            Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(404)
                .message("Not Found")
                .body("".toResponseBody())
                .build()
        }.build()
        val repository = ApiHewanRepository("https://ternakku.invalid/mobile/", manager, client)

        assertEquals(DataResult.Failure(FailureKind.NOT_FOUND), repository.getDetail("a/b"))
    }

    private fun storedSession() = SessionManager(object : SessionStore {
        private var stored: LoginSession? = LoginSession("test-token", "test@example.invalid")

        override fun readToken() = stored?.token
        override fun readEmail() = stored?.email.orEmpty()
        override fun save(session: LoginSession) {
            stored = session
        }
        override fun clear() {
            stored = null
        }
    })
}
