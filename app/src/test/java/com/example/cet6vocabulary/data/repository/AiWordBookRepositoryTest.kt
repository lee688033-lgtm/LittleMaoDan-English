package com.example.cet6vocabulary.data.repository

import com.example.cet6vocabulary.data.ai.AiWordExample
import com.example.cet6vocabulary.data.ai.AiWordInfo
import com.example.cet6vocabulary.data.local.dao.AiWordDao
import com.example.cet6vocabulary.data.local.entity.AiWordEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeAiWordDao : AiWordDao {
    val rows = linkedMapOf<String, AiWordEntity>()

    override suspend fun getAll(): List<AiWordEntity> =
        rows.values.sortedWith(compareByDescending<AiWordEntity> { it.addedTime }.thenBy { it.word })

    override suspend fun contains(word: String): Boolean = rows.containsKey(word)

    override suspend fun insert(entity: AiWordEntity) {
        rows[entity.word] = entity
    }

    override suspend fun delete(word: String) {
        rows.remove(word)
    }

    override suspend fun count(): Int = rows.size

    override suspend fun deleteAll() {
        rows.clear()
    }
}

class AiWordBookRepositoryTest {

    private fun info(word: String, meaning: String) = AiWordInfo(
        word = word,
        phonetic = "/test/",
        partOfSpeech = "adj.",
        meanings = listOf(meaning),
        examples = listOf(AiWordExample("example $word", "例句")),
        collocations = emptyList()
    )

    @Test
    fun `saving twice keeps one entry and updates the definition`() = runBlocking {
        val dao = FakeAiWordDao()
        val repository = AiWordBookRepository(dao)

        assertTrue(repository.save(info("Ephemeral", "短暂的"), addedTime = 10L))
        assertTrue(repository.save(info("ephemeral ", "转瞬即逝的"), addedTime = 20L))

        assertEquals(1, repository.getCount())
        assertTrue(repository.contains("EPHEMERAL"))
        assertEquals(listOf("转瞬即逝的"), repository.getAiWords().single().meanings)
    }

    @Test
    fun `a result without a headword is not stored`() = runBlocking {
        val repository = AiWordBookRepository(FakeAiWordDao())

        assertFalse(repository.save(info("   ", "无"), addedTime = 1L))
        assertEquals(0, repository.getCount())
    }

    @Test
    fun `removal ignores case and padding`() = runBlocking {
        val repository = AiWordBookRepository(FakeAiWordDao())
        repository.save(info("Lucid", "清晰的"), addedTime = 1L)

        repository.remove("  LUCID ")

        assertEquals(0, repository.getCount())
        assertFalse(repository.contains("lucid"))
    }

    @Test
    fun `newest word comes first`() = runBlocking {
        val repository = AiWordBookRepository(FakeAiWordDao())
        repository.save(info("older", "旧"), addedTime = 1L)
        repository.save(info("newer", "新"), addedTime = 2L)

        assertEquals(listOf("newer", "older"), repository.getAiWords().map { it.word })
    }
}
