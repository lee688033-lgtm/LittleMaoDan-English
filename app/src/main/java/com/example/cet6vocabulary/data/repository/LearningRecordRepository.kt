package com.example.cet6vocabulary.data.repository

import com.example.cet6vocabulary.data.local.dao.LearningRecordDao
import com.example.cet6vocabulary.data.local.entity.toEntity
import com.example.cet6vocabulary.data.local.entity.toModel
import com.example.cet6vocabulary.data.model.LearningRecord
import com.example.cet6vocabulary.data.model.ReviewSchedule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class LearningRecordRepository(
    private val dao: LearningRecordDao,
    private val dailyActivity: DailyActivityRepository
) {
    private val writeMutex = Mutex()

    suspend fun getRecord(wordId: Int): LearningRecord? = withContext(Dispatchers.IO) {
        dao.getByWordId(wordId)?.toModel()
    }

    suspend fun getAllRecords(): List<LearningRecord> = withContext(Dispatchers.IO) {
        dao.getAll().map { it.toModel() }
    }

    suspend fun recordCorrect(wordId: Int): LearningRecord = withContext(Dispatchers.IO) {
        writeMutex.withLock { record(wordId, correct = true) }
    }

    suspend fun recordWrong(wordId: Int): LearningRecord = withContext(Dispatchers.IO) {
        writeMutex.withLock { record(wordId, correct = false) }
    }

    suspend fun clearRecord(wordId: Int) = withContext(Dispatchers.IO) {
        writeMutex.withLock { dao.deleteByWordId(wordId) }
    }

    private suspend fun record(wordId: Int, correct: Boolean): LearningRecord {
        val existing = dao.getByWordId(wordId)?.toModel() ?: LearningRecord(wordId = wordId)
        val now = System.currentTimeMillis()
        val updated = existing.copy(
            spellCount = existing.spellCount + 1,
            correctCount = existing.correctCount + if (correct) 1 else 0,
            wrongCount = existing.wrongCount + if (correct) 0 else 1,
            mastery = when {
                !correct -> 1
                existing.correctCount + 1 >= 3 -> 3
                else -> 2
            },
            lastStudyTime = now,
            // 答对按 1/3/7/15/30 天逐级拉开，答错立即到期；间隔由上一对时间戳反推。
            nextReviewTime = ReviewSchedule.nextReviewAt(existing, correct, now)
        )
        dao.insert(updated.toEntity())
        // 打卡与学习记录共用同一次判定：拼写与待复习两个入口都不用额外调用。
        dailyActivity.recordPractice(wordId, correct)
        return updated
    }
}
