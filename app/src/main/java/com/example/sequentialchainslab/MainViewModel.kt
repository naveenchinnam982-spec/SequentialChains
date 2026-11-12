package com.example.sequentialchainslab

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel : ViewModel() {

    private val _steps = MutableLiveData<List<ChainStepUi>>(emptyList())
    val steps: LiveData<List<ChainStepUi>> = _steps

    private val _finalJson = MutableLiveData<String>()
    val finalJson: LiveData<String> = _finalJson

    private val _isRunning = MutableLiveData<Boolean>(false)
    val isRunning: LiveData<Boolean> = _isRunning

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun runChain(input: String) {
        _isRunning.value = true
        _error.value = null
        _finalJson.value = ""
        
        // Initialize 5 steps
        val initialSteps = listOf(
            ChainStepUi(1, "Clean"),
            ChainStepUi(2, "Tokenize"),
            ChainStepUi(3, "Enrich"),
            ChainStepUi(4, "Summarize"),
            ChainStepUi(5, "Structure")
        )
        _steps.value = initialSteps

        viewModelScope.launch {
            try {
                val result = SequentialChainEngine.runChain(
                    input = input,
                    onStepStart = { stepId ->
                        // Switch to main thread to avoid race conditions when reading/writing LiveData
                        viewModelScope.launch(Dispatchers.Main) {
                            updateStep(stepId) { it.copy(status = StepStatus.RUNNING) }
                        }
                    },
                    onStepDone = { chainStep ->
                        viewModelScope.launch(Dispatchers.Main) {
                            updateStep(chainStep.id) { 
                                it.copy(status = StepStatus.DONE, output = chainStep.output) 
                            }
                        }
                    }
                )
                
                // Final JSON is the output of the 5th step
                val finalStepOut = result.steps.find { it.id == 5 }?.output ?: ""
                withContext(Dispatchers.Main) {
                    _finalJson.value = finalStepOut
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    // Find currently running step and mark it error
                    val currentSteps = _steps.value ?: emptyList()
                    val runningStep = currentSteps.find { it.status == StepStatus.RUNNING }
                    if (runningStep != null) {
                        updateStep(runningStep.id) { it.copy(status = StepStatus.ERROR) }
                    }
                    _error.value = e.message ?: "Unknown error occurred"
                }
            } finally {
                withContext(Dispatchers.Main) {
                    _isRunning.value = false
                }
            }
        }
    }

    // Must be called on the Main thread
    private fun updateStep(id: Int, modifier: (ChainStepUi) -> ChainStepUi) {
        val currentList = _steps.value?.toMutableList() ?: return
        val index = currentList.indexOfFirst { it.id == id }
        if (index != -1) {
            currentList[index] = modifier(currentList[index])
            _steps.value = currentList
        }
    }

    fun clear() {
        _steps.value = emptyList()
        _finalJson.value = ""
        _error.value = null
        _isRunning.value = false
    }
}