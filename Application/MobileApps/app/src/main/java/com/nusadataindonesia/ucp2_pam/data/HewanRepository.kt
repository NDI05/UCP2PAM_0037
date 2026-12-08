package com.nusadataindonesia.ucp2_pam.data

import com.nusadataindonesia.ucp2_pam.data.model.DataResult
import com.nusadataindonesia.ucp2_pam.data.model.Hewan
import com.nusadataindonesia.ucp2_pam.data.model.HewanInput
import com.nusadataindonesia.ucp2_pam.data.model.LoginSession

interface HewanRepository {
    suspend fun login(email: String, password: String): DataResult<LoginSession>

    suspend fun getDaftar(): DataResult<List<Hewan>>

    suspend fun getDetail(id: String): DataResult<Hewan>

    suspend fun tambah(input: HewanInput): DataResult<Unit>

    suspend fun ubah(id: String, input: HewanInput): DataResult<Unit>

    suspend fun hapus(id: String): DataResult<Unit>
}
