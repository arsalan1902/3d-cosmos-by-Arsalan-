package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.CosmosAiRepository
import com.example.model.CelestialObject
import com.example.model.CosmicRegion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "CosmosViewModel"

sealed interface AiTextUiState {
    data object Idle : AiTextUiState
    data object Loading : AiTextUiState
    data class Streaming(val text: String) : AiTextUiState
    data class Success(val text: String) : AiTextUiState
    data class Error(val message: String) : AiTextUiState
}

data class CosmosUiState(
    val currentRegion: CosmicRegion = CosmicRegion.SOLAR,
    val isPlaying: Boolean = true,
    val simSpeed: Float = 1.0f,
    val showOrbits: Boolean = true,
    val showLabels: Boolean = true,
    val selectedObject: CelestialObject? = null,
    val isWarpJumping: Boolean = false,
    val cameraResetTrigger: Int = 0,
    val aiQuestionInput: String = "",
    val aiAnswerState: AiTextUiState = AiTextUiState.Idle,
    val isLiveFeedOpen: Boolean = false,
    val liveFeedState: AiTextUiState = AiTextUiState.Idle
)

class CosmosViewModel(
    private val aiRepository: CosmosAiRepository = CosmosAiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CosmosUiState())
    val uiState: StateFlow<CosmosUiState> = _uiState.asStateFlow()

    private var aiAnswerJob: Job? = null
    private var liveFeedJob: Job? = null

    fun selectRegion(region: CosmicRegion) {
        aiAnswerJob?.cancel()
        _uiState.update {
            it.copy(
                currentRegion = region,
                selectedObject = null,
                aiQuestionInput = "",
                aiAnswerState = AiTextUiState.Idle
            )
        }
    }

    fun selectObject(celestialObject: CelestialObject) {
        val isDifferent = _uiState.value.selectedObject?.id != celestialObject.id
        if (isDifferent) {
            aiAnswerJob?.cancel()
        }
        _uiState.update {
            it.copy(
                selectedObject = celestialObject,
                aiQuestionInput = if (isDifferent) "" else it.aiQuestionInput,
                aiAnswerState = if (isDifferent) AiTextUiState.Idle else it.aiAnswerState
            )
        }
    }

    fun closeObjectDrawer() {
        aiAnswerJob?.cancel()
        _uiState.update {
            it.copy(
                selectedObject = null,
                aiQuestionInput = "",
                aiAnswerState = AiTextUiState.Idle
            )
        }
    }

    fun resetCamera() {
        aiAnswerJob?.cancel()
        _uiState.update {
            it.copy(
                selectedObject = null,
                aiQuestionInput = "",
                aiAnswerState = AiTextUiState.Idle,
                cameraResetTrigger = it.cameraResetTrigger + 1
            )
        }
    }

    fun togglePlayPause() {
        _uiState.update { it.copy(isPlaying = !it.isPlaying) }
    }

    fun updateSpeed(speed: Float) {
        _uiState.update { it.copy(simSpeed = speed.coerceIn(0f, 5f)) }
    }

    fun toggleOrbits() {
        _uiState.update { it.copy(showOrbits = !it.showOrbits) }
    }

    fun toggleLabels() {
        _uiState.update { it.copy(showLabels = !it.showLabels) }
    }

    fun triggerWormholeWarpJump() {
        if (_uiState.value.isWarpJumping) return
        viewModelScope.launch {
            aiAnswerJob?.cancel()
            _uiState.update {
                it.copy(
                    isWarpJumping = true,
                    selectedObject = null,
                    aiQuestionInput = "",
                    aiAnswerState = AiTextUiState.Idle
                )
            }
            delay(750L)
            _uiState.update {
                it.copy(
                    currentRegion = CosmicRegion.EXOPLANETS,
                    cameraResetTrigger = it.cameraResetTrigger + 1
                )
            }
            delay(380L)
            _uiState.update { it.copy(isWarpJumping = false) }
        }
    }

    fun updateAiQuestion(text: String) {
        _uiState.update { it.copy(aiQuestionInput = text) }
    }

    fun askAiAstrophysicist(overrideQuestion: String? = null) {
        val selected = _uiState.value.selectedObject ?: return
        val question = (overrideQuestion ?: _uiState.value.aiQuestionInput).trim()
        if (question.isEmpty()) return

        if (overrideQuestion != null) {
            _uiState.update { it.copy(aiQuestionInput = overrideQuestion) }
        }

        aiAnswerJob?.cancel()
        aiAnswerJob = viewModelScope.launch {
            _uiState.update { it.copy(aiAnswerState = AiTextUiState.Loading) }
            try {
                val finalAnswer = aiRepository.streamAstrophysicistAnswer(
                    celestialObject = selected,
                    question = question,
                    onReset = {
                        _uiState.update { it.copy(aiAnswerState = AiTextUiState.Loading) }
                    },
                    onChunk = { accumulated ->
                        _uiState.update {
                            it.copy(aiAnswerState = AiTextUiState.Streaming(accumulated))
                        }
                    }
                )
                if (finalAnswer.isNotBlank()) {
                    _uiState.update { it.copy(aiAnswerState = AiTextUiState.Success(finalAnswer)) }
                } else {
                    _uiState.update {
                        it.copy(aiAnswerState = AiTextUiState.Error("No response received from Gemini."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI astrophysicist query timed out", e)
                _uiState.update {
                    it.copy(
                        aiAnswerState = AiTextUiState.Error(
                            "Deep space link timed out. Please try again."
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI astrophysicist query failed", e)
                _uiState.update {
                    it.copy(
                        aiAnswerState = AiTextUiState.Error(
                            e.localizedMessage ?: "Failed to connect to AI astrophysicist."
                        )
                    )
                }
            }
        }
    }

    fun openLiveSpaceFeed() {
        val currentState = _uiState.value.liveFeedState
        _uiState.update { it.copy(isLiveFeedOpen = true) }
        if (currentState is AiTextUiState.Idle || currentState is AiTextUiState.Error) {
            refreshLiveSpaceFeed()
        }
    }

    fun closeLiveSpaceFeed() {
        _uiState.update { it.copy(isLiveFeedOpen = false) }
    }

    fun refreshLiveSpaceFeed() {
        liveFeedJob?.cancel()
        liveFeedJob = viewModelScope.launch {
            _uiState.update { it.copy(liveFeedState = AiTextUiState.Loading) }
            try {
                val content = aiRepository.streamLiveSpaceFeed(
                    onReset = {
                        _uiState.update { it.copy(liveFeedState = AiTextUiState.Loading) }
                    },
                    onChunk = { accumulated ->
                        _uiState.update {
                            it.copy(liveFeedState = AiTextUiState.Streaming(accumulated))
                        }
                    }
                )
                if (content.isNotBlank()) {
                    _uiState.update { it.copy(liveFeedState = AiTextUiState.Success(content)) }
                } else {
                    _uiState.update {
                        it.copy(liveFeedState = AiTextUiState.Error("No space feed updates received."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Live space feed timed out", e)
                _uiState.update {
                    it.copy(
                        liveFeedState = AiTextUiState.Error(
                            "Space feed timed out. Tap Refresh to try again."
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Live space feed failed", e)
                _uiState.update {
                    it.copy(
                        liveFeedState = AiTextUiState.Error(
                            e.localizedMessage ?: "Unable to fetch live space discoveries."
                        )
                    )
                }
            }
        }
    }
}
