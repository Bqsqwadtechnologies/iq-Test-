package com.bqsqwad.iqtester

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bqsqwad.iqtester.billing.BillingManager
import com.bqsqwad.iqtester.data.Comment
import com.bqsqwad.iqtester.data.Question
import com.bqsqwad.iqtester.data.QuestionBank
import com.bqsqwad.iqtester.data.TestDef
import com.bqsqwad.iqtester.data.TestResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class QuizState(
    val test: TestDef,
    val questions: List<Question>,
    val index: Int = 0,
    val answers: List<Int?> = List(questions.size) { null },
    val startedAt: Long = System.currentTimeMillis(),
) {
    val current get() = questions[index]
    val answeredCount get() = answers.count { it != null }
}

sealed interface PayState {
    data object Idle : PayState
    data object Working : PayState
    data class Message(val text: String) : PayState
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val a = app as BqiqApp
    val repo = a.repo
    val billing = a.billing

    val onboarded = repo.onboarded.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val name = repo.name.stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val results = repo.results.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val localComments = repo.localComments.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val prices = billing.prices

    private val _quiz = MutableStateFlow<QuizState?>(null)
    val quiz: StateFlow<QuizState?> = _quiz.asStateFlow()

    private val _pay = MutableStateFlow<PayState>(PayState.Idle)
    val pay: StateFlow<PayState> = _pay.asStateFlow()
    val unlockedEvents = MutableSharedFlow<String>(extraBufferCapacity = 2)

    private val _community = MutableStateFlow<List<Comment>>(emptyList())
    val community: StateFlow<List<Comment>> = _community.asStateFlow()
    val communityOnline get() = repo.remote.enabled

    /** The result currently waiting on the paywall, if any. */
    private var payingFor: String? = null
    private var payingProduct: String? = null

    init {
        viewModelScope.launch {
            billing.events.collect { e ->
                when (e) {
                    is BillingManager.Event.Unlocked -> {
                        val id = payingFor
                        if (id != null && payingProduct == e.productId) {
                            repo.unlock(id); payingFor = null; payingProduct = null; _pay.value = PayState.Idle; unlockedEvents.emit(id)
                        } else repo.addCredit(e.productId)
                    }
                    BillingManager.Event.Cancelled -> _pay.value = PayState.Idle
                    BillingManager.Event.Pending -> _pay.value = PayState.Message("Your payment is pending. Your result unlocks as soon as the store confirms it.")
                    is BillingManager.Event.Failed -> _pay.value = PayState.Message(e.message)
                }
            }
        }
        refreshCommunity()
    }

    fun finishOnboarding(n: String) = viewModelScope.launch { repo.setOnboarded(n) }
    fun setName(n: String) = viewModelScope.launch { repo.setName(n) }

    fun startTest(id: String) {
        val t = QuestionBank.test(id)
        val picked = t.bank.shuffled().take(t.questionsPerAttempt).map { q ->
            if (!t.shuffleOptions) q else {
                val order = q.options.indices.shuffled()
                q.copy(options = order.map { q.options[it] }, weights = order.map { q.weights[it] })
            }
        }
        _quiz.value = QuizState(t, picked)
    }

    fun answer(option: Int) { _quiz.value = _quiz.value?.let { s -> s.copy(answers = s.answers.toMutableList().also { it[s.index] = option }) } }
    fun next() { _quiz.value = _quiz.value?.let { if (it.index < it.questions.lastIndex) it.copy(index = it.index + 1) else it } }
    fun prev() { _quiz.value = _quiz.value?.let { if (it.index > 0) it.copy(index = it.index - 1) else it } }

    /** Scores the attempt, stores it (locked) and returns the result ID. */
    suspend fun submit(): String {
        val s = _quiz.value ?: return ""
        var points = 0; var max = 0; var correct = 0
        val catPts = mutableMapOf<String, Int>(); val catMax = mutableMapOf<String, Int>()
        s.questions.forEachIndexed { i, q ->
            val got = s.answers[i]?.let { q.weights[it] } ?: 0
            points += got; max += q.maxPoints
            if (got == q.maxPoints) correct++
            catPts[q.category] = (catPts[q.category] ?: 0) + got
            catMax[q.category] = (catMax[q.category] ?: 0) + q.maxPoints
        }
        val r = TestResult(
            id = UUID.randomUUID().toString(), testId = s.test.id, timestamp = System.currentTimeMillis(),
            points = points, maxPoints = max, correct = correct, total = s.questions.size,
            seconds = ((System.currentTimeMillis() - s.startedAt) / 1000).toInt(),
            categoryScores = catPts.mapValues { (k, v) -> if ((catMax[k] ?: 0) == 0) 0f else v.toFloat() / catMax.getValue(k) },
            unlocked = false,
        )
        repo.saveResult(r)
        return r.id
    }

    fun unlock(activity: Activity, resultId: String, testId: String) = viewModelScope.launch {
        val product = BillingManager.productFor(testId)
        if (repo.useCredit(product)) { repo.unlock(resultId); unlockedEvents.emit(resultId); return@launch }
        payingFor = resultId; payingProduct = product
        _pay.value = PayState.Working
        if (!billing.launch(activity, product)) { payingFor = null; payingProduct = null }
    }

    /** Debug builds only: unlock without paying so the flow can be tested before Play Console setup. */
    fun debugUnlock(resultId: String) = viewModelScope.launch {
        if (BuildConfig.DEBUG) { repo.unlock(resultId); unlockedEvents.emit(resultId) }
    }

    fun dismissPayMessage() { _pay.value = PayState.Idle }

    fun refreshCommunity() = viewModelScope.launch { _community.value = repo.remote.fetch() }

    fun postComment(text: String, rating: Int, testId: String, scoreText: String) = viewModelScope.launch {
        val author = name.value.ifBlank { "Anonymous" }
        val c = Comment(UUID.randomUUID().toString(), author, text.trim(), rating, testId, scoreText, System.currentTimeMillis(), mine = true)
        repo.addComment(c)
        refreshCommunity()
    }

    fun deleteComment(id: String) = viewModelScope.launch { repo.deleteComment(id) }
    fun resetAll() = viewModelScope.launch { repo.clearAll() }
}
