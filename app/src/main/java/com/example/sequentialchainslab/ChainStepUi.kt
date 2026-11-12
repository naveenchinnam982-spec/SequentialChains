package com.example.sequentialchainslab

data class ChainStepUi(
    val id: Int,
    val name: String,
    val status: StepStatus = StepStatus.PENDING,
    val output: String = ""
)