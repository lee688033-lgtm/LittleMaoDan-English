package com.example.cet6vocabulary.data.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiWordCodecTest {

    private val info = AiWordInfo(
        word = "  Serendipity ",
        phonetic = "/ˌserənˈdɪpəti/",
        partOfSpeech = "n.",
        meanings = listOf("意外发现珍奇事物的本领", "机缘巧合"),
        examples = listOf(
            AiWordExample("Finding this cafe was pure serendipity.", "找到这家咖啡馆纯属机缘巧合。"),
            AiWordExample("Science often advances by serendipity.", "科学常常因意外发现而进步。")
        ),
        collocations = listOf("pure serendipity", "by serendipity")
    )

    @Test
    fun `entity round trip keeps every field`() {
        val entity = info.toAiWordEntity(addedTime = 123L)
        assertEquals("serendipity", entity.word)
        assertEquals(123L, entity.addedTime)

        val restored = entity.toAiWordInfo()
        assertEquals("serendipity", restored.word)
        assertEquals("/ˌserənˈdɪpəti/", restored.phonetic)
        assertEquals("n.", restored.partOfSpeech)
        assertEquals(info.meanings, restored.meanings)
        assertEquals(info.examples, restored.examples)
        assertEquals(info.collocations, restored.collocations)
    }

    @Test
    fun `headwords are compared without case or padding`() {
        assertEquals("ephemeral", normalizeHeadword("  Ephemeral "))
        assertEquals(normalizeHeadword("Ephemeral"), normalizeHeadword("ephemeral"))
    }

    @Test
    fun `blank lines never reach storage`() {
        val sparse = AiWordInfo(
            word = "lucid",
            phonetic = "",
            partOfSpeech = "adj.",
            meanings = listOf("清晰的", "  ", ""),
            examples = listOf(AiWordExample("", ""), AiWordExample("a lucid explanation", "")),
            collocations = emptyList()
        ).toAiWordEntity(1L)

        assertEquals("清晰的", sparse.meanings)
        assertEquals("a lucid explanation\u0001", sparse.examples)
        assertEquals("", sparse.collocations)

        val restored = sparse.toAiWordInfo()
        assertEquals(listOf("清晰的"), restored.meanings)
        assertEquals(listOf(AiWordExample("a lucid explanation", "")), restored.examples)
        assertTrue(restored.collocations.isEmpty())
    }

    @Test
    fun `a word with no spelling encodes to an empty key`() {
        val blank = info.copy(word = "   ").toAiWordEntity(1L)
        assertEquals("", blank.word)
    }
}
