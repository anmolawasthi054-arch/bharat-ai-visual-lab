package com.example.data.local

import kotlinx.coroutines.flow.Flow

class VaultRepository(private val vaultDao: VaultDao) {
    val allSnapshots: Flow<List<VaultEntity>> = vaultDao.getAllSnapshots()

    suspend fun saveSnapshot(snapshot: VaultEntity) {
        vaultDao.insertSnapshot(snapshot)
    }

    suspend fun deleteSnapshot(id: Int) {
        vaultDao.deleteById(id)
    }

    companion object {
        fun encodeParams(params: Map<String, Float>): String {
            return params.entries.joinToString(";") { "${it.key}=${it.value}" }
        }

        fun decodeParams(encoded: String): Map<String, Float> {
            if (encoded.isBlank()) return emptyMap()
            return encoded.split(";")
                .mapNotNull { pair ->
                    val parts = pair.split("=")
                    if (parts.size == 2) {
                        val value = parts[1].toFloatOrNull() ?: return@mapNotNull null
                        parts[0] to value
                    } else null
                }
                .toMap()
        }
    }
}
