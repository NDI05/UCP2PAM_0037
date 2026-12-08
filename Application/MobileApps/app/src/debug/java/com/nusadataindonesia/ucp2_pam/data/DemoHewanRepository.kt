package com.nusadataindonesia.ucp2_pam.data

import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.data.model.Hewan
import com.nusadataindonesia.ucp2_pam.data.model.HewanInput
import com.nusadataindonesia.ucp2_pam.data.model.LoginSession
import com.nusadataindonesia.ucp2_pam.data.model.RegisteredAccount
import com.nusadataindonesia.ucp2_pam.domain.RegisterValidator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Repository demo debug dengan transaksi in-memory. Data kembali ke fixture
 * setiap proses aplikasi dimulai ulang.
 */
class DemoHewanRepository : HewanRepository {
    private data class DemoAccount(
        val id: String,
        val username: String,
        val email: String,
        val password: String,
    )

    private val data = MutableStateFlow(DemoFixtures.hewan())
    private val accounts = mutableListOf(
        DemoAccount(
            id = "1",
            username = DemoFixtures.USERNAME,
            email = DemoFixtures.EMAIL,
            password = DemoFixtures.PASSWORD,
        ),
    )
    private var nextAccountId = 2L

    override suspend fun login(email: String, password: String): DataResult<LoginSession> {
        delay(450)
        val normalizedEmail = RegisterValidator.normalizeEmail(email)
        val account = synchronized(accounts) {
            accounts.firstOrNull { it.email.equals(normalizedEmail, ignoreCase = true) }
        }
        return if (account != null && password == account.password) {
            DataResult.Success(LoginSession(token = "demo-session", email = account.email))
        } else {
            DataResult.Failure(FailureKind.INVALID_CREDENTIALS)
        }
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String,
    ): DataResult<RegisteredAccount> {
        delay(450)
        val normalizedUsername = RegisterValidator.normalizeUsername(username)
        val normalizedEmail = RegisterValidator.normalizeEmail(email)
        return synchronized(accounts) {
            val duplicate = accounts.any {
                it.email.equals(normalizedEmail, ignoreCase = true) ||
                    it.username.equals(normalizedUsername, ignoreCase = true)
            }
            if (duplicate) {
                DataResult.Failure(FailureKind.DUPLICATE)
            } else {
                val account = DemoAccount(
                    id = (nextAccountId++).toString(),
                    username = normalizedUsername,
                    email = normalizedEmail,
                    password = password,
                )
                accounts += account
                DataResult.Success(
                    RegisteredAccount(
                        id = account.id,
                        username = account.username,
                        email = account.email,
                    ),
                )
            }
        }
    }

    override suspend fun getDaftar(): DataResult<List<Hewan>> {
        delay(500)
        return DataResult.Success(data.value)
    }

    override suspend fun getDetail(id: String): DataResult<Hewan> {
        delay(300)
        val hewan = data.value.firstOrNull { it.id == id }
            ?: return DataResult.Failure(FailureKind.NOT_FOUND)
        return DataResult.Success(hewan)
    }

    override suspend fun tambah(input: HewanInput): DataResult<Unit> {
        delay(450)
        data.update { current ->
            val nextId = (current.mapNotNull { it.id.toLongOrNull() }.maxOrNull() ?: 0L) + 1L
            listOf(input.toHewan(nextId.toString())) + current
        }
        return DataResult.Success(Unit)
    }

    override suspend fun ubah(id: String, input: HewanInput): DataResult<Unit> {
        delay(450)
        val current = data.value
        if (current.none { it.id == id }) return DataResult.Failure(FailureKind.NOT_FOUND)
        data.update { list ->
            list.map { hewan -> if (hewan.id == id) input.toHewan(id) else hewan }
        }
        return DataResult.Success(Unit)
    }

    override suspend fun hapus(id: String): DataResult<Unit> {
        delay(450)
        val current = data.value
        if (current.none { it.id == id }) return DataResult.Failure(FailureKind.NOT_FOUND)
        data.update { list -> list.filterNot { it.id == id } }
        return DataResult.Success(Unit)
    }

    private fun HewanInput.toHewan(id: String): Hewan = Hewan(
        id = id,
        nama = nama,
        jenis = jenis,
        harga = harga,
        status = status,
        tanggalLahir = tanggalLahir,
    )
}
