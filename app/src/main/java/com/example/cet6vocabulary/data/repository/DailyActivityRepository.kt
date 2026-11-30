package com.example.cet6vocabulary.data.repository

import com.example.cet6vocabulary.data.local.dao.DailyActivityDao
import com.example.cet6vocabulary.data.local.entity.DailyActivityEntity
import com.example.cet6vocabulary.data.local.entity.toEntity
import com.example.cet6vocabulary.data.local.entity.toModel
import com.example.cet6vocabulary.data.model.DailyActivity
import com.example.cet6vocabulary.data.model.dayIndexAt
import com.example.cet6vocabulary.presentation.model.DailyStudySummary
import com.example.cet6vocabulary.presentation.model.WeeklyStudySummary
import com.example.cet6vocabulary.presentation.model.buildDailySummary
import com.example.cet6vocabulary.presentation.model.buildWeeklyStudySummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * 每日学习痕迹的唯一写入口。背诵翻到某个词、拼写 / 待复习判定一次，都会落到这里。
 *
 * 读-改-写放在同一把锁里，避免同一秒里两次练习把计数互相覆盖；Room 的 REPLACE 本身就
 * 是 upsert，不需要依赖 SQLite 3.24 才有的 ON CONFLICT DO UPDATE。
 */
class DailyActivityRepository(
    private val dao: DailyActivityDao,
    private val now: () -> Long = System::currentTimeMillis
) {
    private val writeMutex = Mutex()

    /** 背诵时看到某个词：只增加曝光次数，不创建学习记录。 */
    suspend fun markStudied(wordId: Int) = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            touch(wordId) { it.copy(viewCount = it.viewCount + 1) }
        }
    }

    /** 拼写 / 待复习的一次判定，同时计入当天的练习与对错。 */
    suspend fun recordPractice(wordId: Int, correct: Boolean) = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            touch(wordId) { row ->
                row.copy(
                    spellCount = row.spellCount + 1,
                    correctCount = row.correctCount + if (correct) 1 else 0,
                    wrongCount = row.wrongCount + if (correct) 0 else 1
                )
            }
        }
    }

    suspend fun getSummary(goal: Int): DailyStudySummary = withContext(Dispatchers.IO) {
        buildDailySummary(
            goal = goal,
            today = dayIndexAt(now()),
            activities = dao.getAll().map { it.toModel() }
        )
    }

    suspend fun getWeeklySummary(): WeeklyStudySummary = withContext(Dispatchers.IO) {
        buildWeeklyStudySummary(
            today = dayIndexAt(now()),
            activities = dao.getAll().map { it.toModel() }
        )
    }

    suspend fun getAll(): List<DailyActivity> = withContext(Dispatchers.IO) {
        dao.getAll().map { it.toModel() }
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        writeMutex.withLock { dao.deleteAll() }
    }

    suspend fun replaceAll(rows: List<DailyActivity>) = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            dao.deleteAll()
            rows.forEach { dao.insert(it.toEntity()) }
        }
    }

    private suspend fun touch(wordId: Int, transform: (DailyActivityEntity) -> DailyActivityEntity) {
        val day = dayIndexAt(now())
        val existing = dao.get(day, wordId)
            ?: DailyActivityEntity(day, wordId, 0, 0, 0, 0)
        dao.insert(transform(existing))
    }
}
