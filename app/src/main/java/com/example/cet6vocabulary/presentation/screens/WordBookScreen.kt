package com.example.cet6vocabulary.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.cet6vocabulary.data.ai.AiWordInfo
import com.example.cet6vocabulary.data.ai.toAiWordInfo
import com.example.cet6vocabulary.data.local.entity.AiWordEntity
import com.example.cet6vocabulary.data.local.entity.WordBookEntity
import com.example.cet6vocabulary.data.model.Word
import com.example.cet6vocabulary.data.repository.AiWordBookRepository
import com.example.cet6vocabulary.data.repository.WordBookRepository
import com.example.cet6vocabulary.data.repository.WordRepository
import com.example.cet6vocabulary.ui.components.WordSpeakerButton
import kotlinx.coroutines.launch

private enum class WordBookTab(val label: String) {
    LIBRARY("词库单词"),
    AI("AI 生词")
}

@Composable
fun WordBookScreen(
    words: WordRepository,
    wordBook: WordBookRepository,
    aiWordBook: AiWordBookRepository,
    onStartStudy: () -> Unit,
    onBack: () -> Unit
) {
    var records by remember { mutableStateOf(emptyList<WordBookEntity>()) }
    var wordById by remember { mutableStateOf(emptyMap<Int, Word>()) }
    var aiEntries by remember { mutableStateOf(emptyList<AiWordEntity>()) }
    var tabName by rememberSaveable { mutableStateOf(WordBookTab.LIBRARY.name) }
    val tab = WordBookTab.entries.firstOrNull { it.name == tabName } ?: WordBookTab.LIBRARY
    var tabPicked by remember { mutableStateOf(false) }
    var loadFailed by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    BackHandler(onBack = onBack)
    LaunchedEffect(reloadKey) {
        try {
            val loadedWords = words.getAllWords().associateBy { it.id }
            val loadedRecords = wordBook.getAllWordBookRecords()
            wordById = loadedWords
            records = loadedRecords
            aiEntries = aiWordBook.getAllEntities()
            // Opening from "我的" with only AI words kept should not land on an empty library tab.
            if (!tabPicked && loadedRecords.isEmpty() && aiEntries.isNotEmpty()) {
                tabName = WordBookTab.AI.name
            }
            loadFailed = false
        } catch (_: Exception) {
            loadFailed = true
        }
    }
    val items = remember(records, wordById) {
        records.mapNotNull { record -> wordById[record.wordId]?.let { record to it } }
    }

    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回") }
            Text("我的单词本", style = MaterialTheme.typography.headlineMedium)
        }
        Text(
            "词库单词 ${items.size} 个 · AI 生词 ${aiEntries.size} 个",
            style = MaterialTheme.typography.bodyLarge
        )
        if (loadFailed) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "单词本加载失败",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { reloadKey++ }) { Text("重试") }
            }
        }
        Spacer(Modifier.height(12.dp))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            WordBookTab.entries.forEachIndexed { index, entry ->
                SegmentedButton(
                    selected = tab == entry,
                    onClick = { tabPicked = true; tabName = entry.name },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = WordBookTab.entries.size)
                ) {
                    val count = if (entry == WordBookTab.LIBRARY) items.size else aiEntries.size
                    Text("${entry.label} $count")
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        when (tab) {
            WordBookTab.LIBRARY -> {
                Button(onClick = onStartStudy, enabled = items.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                    Text("开始背诵")
                }
                Spacer(Modifier.height(12.dp))
                if (items.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("单词本还是空的")
                            Spacer(Modifier.height(8.dp))
                            Text("在背诵时遇到不会的单词，可以加入这里。")
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(items, key = { it.first.wordId }) { (_, word) ->
                            WordBookRow(word) { scope.launch { wordBook.removeWord(word.id); reloadKey++ } }
                        }
                    }
                }
            }
            WordBookTab.AI -> {
                Text(
                    "查词时收下的生词。它们只保存在这里，不进入背诵、拼写和复习排期。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                if (aiEntries.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("还没有 AI 生词")
                            Spacer(Modifier.height(8.dp))
                            Text("在 AI 查词里把词库里没有的单词收进来。")
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(aiEntries, key = { it.word }) { entry ->
                            AiWordRow(entry.toAiWordInfo()) {
                                scope.launch { aiWordBook.remove(entry.word); reloadKey++ }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WordBookRow(word: Word, onRemove: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("NO.${word.id}", style = MaterialTheme.typography.labelLarge)
                Text(word.word, style = MaterialTheme.typography.titleLarge)
                if (word.phonetic.isNotBlank()) Text(word.phonetic)
                if (word.partOfSpeech.isNotBlank()) Text(word.partOfSpeech)
                Text(word.meaning)
            }
            TextButton(onClick = onRemove) { Text("移除") }
        }
    }
}

@Composable
private fun AiWordRow(info: AiWordInfo, onRemove: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(info.word, style = MaterialTheme.typography.titleLarge)
                    if (info.phonetic.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            info.phonetic,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    WordSpeakerButton(info.word)
                }
                if (info.partOfSpeech.isNotBlank()) {
                    Text(
                        info.partOfSpeech,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (info.meanings.isNotEmpty()) {
                    Text(
                        info.meanings.joinToString("；"),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                info.examples.firstOrNull()?.en?.takeIf { it.isNotBlank() }?.let { example ->
                    Text(
                        example,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            TextButton(onClick = onRemove) { Text("移除") }
        }
    }
}
