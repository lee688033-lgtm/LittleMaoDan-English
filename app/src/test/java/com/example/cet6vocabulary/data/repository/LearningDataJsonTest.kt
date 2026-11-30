package com.example.cet6vocabulary.data.repository

import com.example.cet6vocabulary.data.local.entity.AiWordEntity
import com.example.cet6vocabulary.data.local.entity.DailyActivityEntity
import com.example.cet6vocabulary.data.local.entity.LearningRecordEntity
import com.example.cet6vocabulary.data.local.entity.StudyProgressEntity
import com.example.cet6vocabulary.data.local.entity.WordBookEntity
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningDataJsonTest {

    @Test
    fun `v1 files still decode and carry no daily activity`() {
        val v1 = """
            {
              "format": "cet6-learning",
              "version": 1,
              "exportedAt": 1,
              "records": [
                {"wordId": 7, "spellCount": 2, "correctCount": 1, "wrongCount": 1,
                 "mastery": 1, "lastStudyTime": 100, "nextReviewTime": null}
              ],
              "wordBook": [{"wordId": 7, "addedTime": 100}],
              "studyProgress": [
                {"progressKey": "sequential", "currentIndex": 3, "randomOrder": null, "updatedTime": 100}
              ]
            }
        """.trimIndent()

        val snapshot = LearningDataJson.decode(v1)
        assertEquals(1, snapshot.records.size)
        assertEquals(7, snapshot.records.first().wordId)
        assertEquals(1, snapshot.wordBook.size)
        assertEquals("sequential", snapshot.studyProgress.first().progressKey)
        assertTrue(snapshot.dailyActivity.isEmpty())
    }

    @Test
    fun `v2 round trip preserves daily activity`() {
        val snapshot = LearningDataSnapshot(
            records = listOf(LearningRecordEntity(7, 2, 1, 1, 1, 100L, null)),
            wordBook = listOf(WordBookEntity(7, 100L)),
            studyProgress = listOf(StudyProgressEntity("sequential", 3, null, 100L)),
            dailyActivity = listOf(
                DailyActivityEntity(20787, 7, 2, 2, 1, 1),
                DailyActivityEntity(20786, 8, 1, 0, 0, 0)
            )
        )

        val encoded = LearningDataJson.encode(snapshot, exportedAt = 100L)
        assertEquals(LearningDataJson.VERSION, JSONObject(encoded).getInt("version"))
        val decoded = LearningDataJson.decode(encoded)

        assertEquals(snapshot.records, decoded.records)
        assertEquals(snapshot.wordBook, decoded.wordBook)
        assertEquals(snapshot.studyProgress, decoded.studyProgress)
        assertEquals(snapshot.dailyActivity, decoded.dailyActivity)
        assertTrue(decoded.aiWords.isEmpty())
    }

    @Test
    fun `v3 round trip preserves ai words`() {
        val aiWord = AiWordEntity(
            word = "serendipity",
            phonetic = "/ˌserənˈdɪpəti/",
            partOfSpeech = "n.",
            meanings = "机缘巧合\n意外发现",
            examples = "pure serendipity\u0001纯属巧合",
            collocations = "by serendipity",
            addedTime = 500L
        )
        val snapshot = LearningDataSnapshot(
            records = emptyList(),
            wordBook = emptyList(),
            studyProgress = emptyList(),
            aiWords = listOf(aiWord)
        )

        val decoded = LearningDataJson.decode(LearningDataJson.encode(snapshot, exportedAt = 1L))
        assertEquals(3, LearningDataJson.VERSION)
        assertEquals(listOf(aiWord), decoded.aiWords)
        assertTrue(!decoded.isEmpty)
    }

    @Test
    fun `v2 files without ai words still decode`() {
        val v2 = """
            {
              "format": "cet6-learning",
              "version": 2,
              "exportedAt": 1,
              "records": [],
              "wordBook": [],
              "studyProgress": [],
              "dailyActivity": [
                {"dayIndex": 20787, "wordId": 7, "viewCount": 1, "spellCount": 0,
                 "correctCount": 0, "wrongCount": 0}
              ]
            }
        """.trimIndent()

        val snapshot = LearningDataJson.decode(v2)
        assertEquals(1, snapshot.dailyActivity.size)
        assertTrue(snapshot.aiWords.isEmpty())
    }

    @Test(expected = LearningDataFormatException::class)
    fun `an ai word without spelling is rejected`() {
        val broken = """
            {"format": "cet6-learning", "version": 3, "exportedAt": 1,
             "records": [], "wordBook": [], "studyProgress": [], "dailyActivity": [],
             "aiWords": [{"word": "   ", "addedTime": 5}]}
        """.trimIndent()
        LearningDataJson.decode(broken)
    }

    @Test(expected = LearningDataFormatException::class)
    fun `future versions are rejected`() {
        val future = """
            {"format": "cet6-learning", "version": 99, "exportedAt": 1,
             "records": [], "wordBook": [], "studyProgress": []}
        """.trimIndent()
        LearningDataJson.decode(future)
    }

    @Test(expected = LearningDataFormatException::class)
    fun `negative daily day index is rejected`() {
        val broken = """
            {"format": "cet6-learning", "version": 2, "exportedAt": 1,
             "records": [], "wordBook": [], "studyProgress": [],
             "dailyActivity": [
               {"dayIndex": -1, "wordId": 7, "viewCount": 1, "spellCount": 0,
                "correctCount": 0, "wrongCount": 0}
             ]}
        """.trimIndent()
        LearningDataJson.decode(broken)
    }
}
