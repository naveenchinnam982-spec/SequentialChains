package com.example.sequentialchainslab

data class ChainResult(
    val original: String,
    val final: String,
    val steps: List<ChainStep>,
    val durationMs: Long
)