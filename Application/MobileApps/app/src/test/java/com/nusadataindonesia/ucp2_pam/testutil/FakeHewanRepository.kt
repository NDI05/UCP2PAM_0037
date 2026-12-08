package com.nusadataindonesia.ucp2_pam.testutil

import com.nusadataindonesia.ucp2_pam.data.HewanRepository
import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.FailureKind
import com.nusadataindonesia.ucp2_pam.data.model.Hewan
import com.nusadataindonesia.ucp2_pam.data.model.HewanInput
import com.nusadataindonesia.ucp2_pam.data.model.LoginSession
import com.nusadataindonesia.ucp2_pam.data.model.RegisteredAccount
import kotlinx.coroutines.delay

class FakeHewanRepository : HewanRepository {
    var registerResult: DataResult<RegisteredAccount> =
        DataResult.Success(
            RegisteredAccount(
                id = "2",
                username = "petugasbaru",
                email = "baru@example.invalid",
            ),
        )
    var registerDelayMillis: Long = 0
    var registerCalls: Int = 0
        private set
    var lastRegister: Triple<String, String, String>? = null
        private set

    override suspend fun login(email: String, password: String): DataResult<LoginSession> =
        DataResult.Failure(FailureKind.INVALID_CREDENTIALS)

    override suspend fun register(
        username: String,
        email: String,
        password: String,
    ): DataResult<RegisteredAccount> {
        registerCalls += 1
        lastRegister = Triple(username, email, password)
        if (registerDelayMillis > 0) delay(registerDelayMillis)
        return registerResult
    }

    override suspend fun getDaftar(): DataResult<List<Hewan>> =
        DataResult.Failure(FailureKind.SERVER)

    override suspend fun getDetail(id: String): DataResult<Hewan> =
        DataResult.Failure(FailureKind.SERVER)

    override suspend fun tambah(input: HewanInput): DataResult<Unit> =
        DataResult.Failure(FailureKind.SERVER)

    override suspend fun ubah(id: String, input: HewanInput): DataResult<Unit> =
        DataResult.Failure(FailureKind.SERVER)

    override suspend fun hapus(id: String): DataResult<Unit> =
        DataResult.Failure(FailureKind.SERVER)
}
