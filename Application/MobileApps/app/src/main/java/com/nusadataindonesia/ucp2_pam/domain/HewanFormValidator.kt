package com.nusadataindonesia.ucp2_pam.domain

import com.nusadataindonesia.ucp2_pam.data.model.HewanInput
import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import java.time.LocalDate

/** Pilihan jenis pada desain. LAINNYA memakai isian teks bebas. */
enum class JenisPilihan(val wireValue: String?) {
    SAPI("Sapi"),
    KAMBING("Kambing"),
    DOMBA("Domba"),
    KERBAU("Kerbau"),
    LAINNYA(null);

    companion object {
        fun fromWire(value: String): JenisPilihan? =
            entries.firstOrNull { it.wireValue.equals(value.trim(), ignoreCase = true) }
    }
}

enum class FormFieldError {
    NAME_REQUIRED,
    NAME_TOO_LONG,
    TYPE_REQUIRED,
    CUSTOM_TYPE_REQUIRED,
    CUSTOM_TYPE_TOO_LONG,
    PRICE_EMPTY,
    PRICE_INVALID,
    PRICE_NOT_POSITIVE,
    PRICE_TOO_LARGE,
    DATE_IN_FUTURE,
    DATE_SERVER_REJECTED,
}

data class FormValidation(
    val nameError: FormFieldError? = null,
    val typeError: FormFieldError? = null,
    val priceError: FormFieldError? = null,
    val dateError: FormFieldError? = null,
    val price: Long? = null,
) {
    val isValid: Boolean
        get() = nameError == null &&
            typeError == null &&
            priceError == null &&
            dateError == null &&
            price != null
}

object HewanFormValidator {
    /** Batas kolom VARCHAR pada kontrak backend. */
    const val MAX_TEXT_LENGTH = 255

    fun validate(
        nama: String,
        jenisPilihan: JenisPilihan?,
        jenisLainnya: String,
        hargaRaw: String,
        tanggalLahir: LocalDate? = null,
        today: LocalDate = TernakDates.today(),
    ): FormValidation {
        val nameError = textError(nama, FormFieldError.NAME_REQUIRED, FormFieldError.NAME_TOO_LONG)
        val typeError = when (jenisPilihan) {
            null -> FormFieldError.TYPE_REQUIRED
            JenisPilihan.LAINNYA -> textError(
                jenisLainnya,
                FormFieldError.CUSTOM_TYPE_REQUIRED,
                FormFieldError.CUSTOM_TYPE_TOO_LONG,
            )
            else -> null
        }
        val priceResult = PriceValidator.validate(hargaRaw)
        val priceError = when (priceResult) {
            PriceResult.Empty -> FormFieldError.PRICE_EMPTY
            PriceResult.InvalidFormat -> FormFieldError.PRICE_INVALID
            PriceResult.NotPositive -> FormFieldError.PRICE_NOT_POSITIVE
            PriceResult.TooLarge -> FormFieldError.PRICE_TOO_LARGE
            is PriceResult.Valid -> null
        }
        val dateError = when {
            tanggalLahir == null -> null
            TernakDates.isAfterToday(tanggalLahir, today) -> FormFieldError.DATE_IN_FUTURE
            else -> null
        }
        return FormValidation(
            nameError = nameError,
            typeError = typeError,
            priceError = priceError,
            dateError = dateError,
            price = (priceResult as? PriceResult.Valid)?.value,
        )
    }

    fun resolveJenis(jenisPilihan: JenisPilihan, jenisLainnya: String): String =
        jenisPilihan.wireValue ?: jenisLainnya.trim()

    private fun textError(
        value: String,
        empty: FormFieldError,
        tooLong: FormFieldError,
    ): FormFieldError? {
        val trimmed = value.trim()
        return when {
            trimmed.isEmpty() -> empty
            trimmed.codePointCount(0, trimmed.length) > MAX_TEXT_LENGTH -> tooLong
            else -> null
        }
    }

    fun toInput(
        nama: String,
        jenisPilihan: JenisPilihan?,
        jenisLainnya: String,
        hargaRaw: String,
        status: StatusTernak,
        tanggalLahir: LocalDate?,
        today: LocalDate = TernakDates.today(),
    ): HewanInput? {
        val validation = validate(
            nama = nama,
            jenisPilihan = jenisPilihan,
            jenisLainnya = jenisLainnya,
            hargaRaw = hargaRaw,
            tanggalLahir = tanggalLahir,
            today = today,
        )
        if (!validation.isValid || jenisPilihan == null || validation.price == null) return null
        return HewanInput(
            nama = nama.trim(),
            jenis = resolveJenis(jenisPilihan, jenisLainnya),
            harga = validation.price,
            status = status,
            tanggalLahir = tanggalLahir,
        )
    }
}
