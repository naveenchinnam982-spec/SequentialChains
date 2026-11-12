package com.example.sequentialchainslab

import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

object SequentialChainEngine {

    suspend fun runChain(
        input: String,
        onStepStart: (id: Int) -> Unit,
        onStepDone: (ChainStep) -> Unit
    ): ChainResult = withContext(Dispatchers.Default) {
        val startTime = System.currentTimeMillis()
        val steps = mutableListOf<ChainStep>()

        // Step 1: Clean
        onStepStart(1)
        delay(400)
        val step1Out = clean(input)
        val step1 = ChainStep(1, "Clean", step1Out)
        steps.add(step1)
        onStepDone(step1)

        // Step 2: Tokenize
        onStepStart(2)
        delay(400)
        val step2Out = tokenize(step1Out)
        val step2 = ChainStep(2, "Tokenize", step2Out)
        steps.add(step2)
        onStepDone(step2)

        // Step 3: Enrich
        onStepStart(3)
        delay(400)
        val step3Out = enrich(step2Out)
        val step3 = ChainStep(3, "Enrich", step3Out)
        steps.add(step3)
        onStepDone(step3)

        // Step 4: Summarize
        onStepStart(4)
        delay(400)
        val step4Out = summarize(step3Out)
        val step4 = ChainStep(4, "Summarize", step4Out)
        steps.add(step4)
        onStepDone(step4)

        // Step 5: Structure
        onStepStart(5)
        delay(400)
        
        val durationMs = System.currentTimeMillis() - startTime
        
        val structureData = mapOf(
            "original" to input,
            "final" to step4Out,
            "steps" to steps,
            "durationMs" to durationMs
        )
        val gson = GsonBuilder().setPrettyPrinting().create()
        val step5Out = gson.toJson(structureData)
        
        val step5 = ChainStep(5, "Structure", step5Out)
        steps.add(step5)
        onStepDone(step5)

        ChainResult(
            original = input,
            final = step4Out,
            steps = steps,
            durationMs = durationMs
        )
    }

    private fun clean(input: String): String {
        return input.trim().replace(Regex("\\s+"), " ").lowercase()
    }

    private fun tokenize(input: String): String {
        val words = input.split(" ")
        return words.filter { it.isNotBlank() }.distinct().joinToString(" ")
    }

    private fun enrich(input: String): String {
        val tokenCount = input.split(" ").filter { it.isNotBlank() }.size
        val charCount = input.length
        return "$input | tokens:$tokenCount | chars:$charCount"
    }

    private fun summarize(input: String): String {
        val words = input.split(" ")
        return if (words.size > 5) {
            words.take(5).joinToString(" ") + "..."
        } else {
            input
        }
    }
}