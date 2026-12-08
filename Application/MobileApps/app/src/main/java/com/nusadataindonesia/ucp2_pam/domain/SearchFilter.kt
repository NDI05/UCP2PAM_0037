package com.nusadataindonesia.ucp2_pam.domain

import com.nusadataindonesia.ucp2_pam.data.model.Hewan

object SearchFilter {
    fun filter(items: List<Hewan>, query: String): List<Hewan> {
        val normalized = query.trim()
        if (normalized.isEmpty()) return items
        return items.filter { hewan ->
            hewan.nama.contains(normalized, ignoreCase = true) ||
                hewan.jenis.contains(normalized, ignoreCase = true)
        }
    }
}
