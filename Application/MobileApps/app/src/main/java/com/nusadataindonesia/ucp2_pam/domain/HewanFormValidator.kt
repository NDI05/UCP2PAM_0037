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
    TYPE_REQUIRED,
    CUSTOM_TYPE_REQUIRED,
    PRICE_EMPTY,
    PRICE_INVALID,
    PRICE_NOT_POSITIVE,
    PRICE_TOO_LARGE,
}

data class FormValidation(
    val nameError: FormFieldError? = null,
    val typeError: FormFieldError? = null,
    val priceError: FormFieldError? = null,
    val price: Long? = null,
) {
    val isValid: Boolean
        get() = nameError == null && typeError == null && priceError == null && price != null
}

object HewanFormValidator {
    fun validate(
        nama: String,
        jenisPilihan: JenisPilihan?,
        jenisLainnya: String,
        hargaRaw: String,
    ): FormValidation {
        val nameError = if (nama.isBlank()) FormFieldError.NAME_REQUIRED else null
        val typeError = when {
            jenisPilihan == null -> FormFieldError.TYPE_REQUIRED
            jenisPilihan == JenisPilihan.LAINNYA && jenisLainnya.isBlank() ->
                FormFieldError.CUSTOM_TYPE_REQUIRED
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
        return FormValidation(
            nameError = nameError,
            typeError = typeError,
            priceError = priceError,
            price = (priceResult as? PriceResult.Valid)?.value,
        )
    }

    fun resolveJenis(jenisPilihan: JenisPilihan, jenisLainnya: String): String =
        jenisPilihan.wireValue ?: jenisLainnya.trim()

    fun toInput(
        nama: String,
        jenisPilihan: JenisPilihan?,
        jenisLainnya: String,
        hargaRaw: String,
        status: StatusTernak,
        tanggalLahir: LocalDate?,
    ): HewanInput? {
        val validation = validate(nama, jenisPilihan, jenisLainnya, hargaRaw)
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
