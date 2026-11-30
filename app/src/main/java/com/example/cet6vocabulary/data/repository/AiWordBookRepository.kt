package com.example.cet6vocabulary.data.repository

import com.example.cet6vocabulary.data.ai.AiWordInfo
import com.example.cet6vocabulary.data.ai.normalizeHeadword
import com.example.cet6vocabulary.data.ai.toAiWordEntity
import com.example.cet6vocabulary.data.ai.toAiWordInfo
import com.example.cet6vocabulary.data.local.dao.AiWordDao
import com.example.cet6vocabulary.data.local.entity.AiWordEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Words kept from AI lookups. They are display-only: the study, spelling and review flows walk the
 * bundled word list by id, so an AI word cannot enter them and no learning record is written here.
 */
class AiWordBookRepository(private val dao: AiWordDao) {
    private val writeMutex = Mutex()

    /** Returns false when the model produced no headword, so nothing can be looked up later. */
    suspend fun save(info: AiWordInfo, addedTime: Long = System.currentTimeMillis()): Boolean =
        withContext(Dispatchers.IO) {
            val entity = info.toAiWordEntity(addedTime)
            if (entity.word.isEmpty()) return@withContext false
            writeMutex.withLock { dao.insert(entity) }
            true
        }

    suspend fun remove(word: String) = withContext(Dispatchers.IO) {
        writeMutex.withLock { dao.delete(normalizeHeadword(word)) }
    }

    suspend fun contains(word: String): Boolean = withContext(Dispatchers.IO) {
        val key = normalizeHeadword(word)
        key.isNotEmpty() && dao.contains(key)
    }

    suspend fun getAllEntities(): List<AiWordEntity> = withContext(Dispatchers.IO) { dao.getAll() }

    suspend fun getAiWords(): List<AiWordInfo> = getAllEntities().map { it.toAiWordInfo() }

    suspend fun getCount(): Int = withContext(Dispatchers.IO) { dao.count() }
}
