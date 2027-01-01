package com.ssg9099.sadhanamanager.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.ssg9099.sadhanamanager.data.*
import com.ssg9099.sadhanamanager.repository.SadhanaRepository
import com.ssg9099.sadhanamanager.worker.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

class SadhanaViewModel(app: Application, private val saved: SavedStateHandle) : AndroidViewModel(app) {
    val repo = SadhanaRepository(app)
    private val state = MutableStateFlow(SadhanaUiState())
    val ui = state.asStateFlow()
    private val writer = Mutex()
    private var delayed: Job? = null
    private var loading: Job? = null

    init { open(LocalDate.parse(saved.get<String>("day") ?: LocalDate.now().toString())) }

    fun edit(card: SadhanaWithSessions, goal: Int, immediate: Boolean = false) {
        if (card.record.date != state.value.card?.record?.date) return
        val updated = card.copy(record = card.record.copy(
            roundsCompleted = card.rounds, goal = card.target(goal)))
        state.value = SadhanaUiState(updated, saving = true)
        delayed?.cancel()
        delayed = viewModelScope.launch {
            if (!immediate) delay(320)
            flush()
        }
    }

    val goalSaveFailed = MutableStateFlow(false)

    fun applyGoal(goal: Int) {
        val today = LocalDate.now().toString()
        state.update { current ->
            val card = current.card ?: return@update current
            if (card.record.date < today || card.record.goal == goal) current
            else current.copy(card = card.copy(record = card.record.copy(goal = goal, chantingCompletedTime = "")))
        }
        viewModelScope.launch {
            try {
                writer.withLock { repo.dao.applyGoalFrom(today, goal) }
                refreshWidget(getApplication())
                goalSaveFailed.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                goalSaveFailed.value = true
            }
        }
    }

    fun flush() { viewModelScope.launch { persist() } }

    // One ordered writer. A completed write may only acknowledge its own snapshot.
    suspend fun persist(): Boolean = writer.withLock {
        while (state.value.saving || state.value.failed) {
            val snapshot = state.value
            val card = snapshot.card ?: return false
            try {
                repo.dao.save(card)
                state.compareAndSet(snapshot, SadhanaUiState(card))
                refreshWidget(getApplication())
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                state.compareAndSet(snapshot, SadhanaUiState(card, failed = true))
                return false
            }
        }
        true
    }

    fun open(day: LocalDate) {
        loading?.cancel()
        loading = viewModelScope.launch {
            if (!persist()) return@launch
            saved["day"] = day.toString()
            state.value = SadhanaUiState()
            try { state.value = SadhanaUiState(repo.day(day)) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { state.value = SadhanaUiState(failed = true) }
        }
    }

    fun retry() {
        if (state.value.card == null) open(LocalDate.parse(saved["day"])) else flush()
    }
}

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SettingsDataStore(app)
    private val current = MutableStateFlow<Options?>(null)
    val options = current.asStateFlow()
    private var job: Job? = null
    val failed = MutableStateFlow(false)
    init {
        viewModelScope.launch {
            current.value = store.options.first()
            schedule(app, current.value!!)
        }
    }
    fun change(o: Options, debounce: Boolean = false) {
        current.value = o
        job?.cancel()
        job = viewModelScope.launch {
            if (debounce) delay(350)
            try {
                store.save(o)
                schedule(getApplication(), o)
                refreshWidget(getApplication())
                failed.value = false
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { failed.value = true }
        }
    }
    fun flush() { if (job?.isActive == true) current.value?.let { change(it) } }
}

class HistoryViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SadhanaRepository(app)
    fun month(day: LocalDate) = repo.range(day.withDayOfMonth(1), day.withDayOfMonth(day.lengthOfMonth()))
}

class SummaryViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SadhanaRepository(app)
    fun period(start: LocalDate, end: LocalDate) = repo.range(start, end)
}
