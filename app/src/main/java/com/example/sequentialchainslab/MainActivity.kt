package com.example.sequentialchainslab

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.ColorStateList
import android.os.Bundle
import androidx.core.content.ContextCompat
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.sequentialchainslab.databinding.ActivityMainBinding
import com.example.sequentialchainslab.databinding.ItemStepBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupButtons()
        observeViewModel()
    }

    private fun setupButtons() {
        binding.btnRun.setOnClickListener {
            val input = binding.edtInput.text.toString().trim()
            if (input.isNotEmpty()) {
                hideKeyboard()
                viewModel.runChain(input)
            } else {
                Toast.makeText(this, getString(R.string.toast_enter_input), Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnClear.setOnClickListener {
            binding.edtInput.text?.clear()
            viewModel.clear()
            hideKeyboard()
        }

        binding.btnCopy.setOnClickListener {
            val jsonText = binding.tvFinalJson.text.toString()
            if (jsonText.isNotBlank()) {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("json", jsonText)
                cm.setPrimaryClip(clip)
                Toast.makeText(this, getString(R.string.toast_copied), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun hideKeyboard() {
        val view = this.currentFocus
        if (view != null) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    private fun observeViewModel() {
        viewModel.isRunning.observe(this) { isRunning ->
            binding.btnRun.isEnabled = !isRunning
            binding.progressBar.visibility = if (isRunning) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { errorMsg ->
            if (errorMsg != null) {
                Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
            }
        }

        viewModel.steps.observe(this) { steps ->
            renderSteps(steps)
        }

        viewModel.finalJson.observe(this) { jsonOut ->
            if (jsonOut.isNullOrBlank()) {
                binding.cvFinalOutput.visibility = View.GONE
                binding.tvFinalJson.text = ""
            } else {
                binding.cvFinalOutput.visibility = View.VISIBLE
                binding.tvFinalJson.text = jsonOut
                // Smooth scroll to bottom to reveal the stylish code block
                binding.scrollView.post {
                    binding.scrollView.smoothScrollTo(0, binding.cvFinalOutput.bottom)
                }
            }
        }
    }

    private fun renderSteps(steps: List<ChainStepUi>) {
        // Only re-add if size doesn't match to allow layout animations to trigger correctly
        if (binding.stepsContainer.childCount != steps.size) {
            binding.stepsContainer.removeAllViews()
            for (step in steps) {
                val stepBinding = ItemStepBinding.inflate(LayoutInflater.from(this), binding.stepsContainer, true)
                stepBinding.root.tag = step.id
                updateStepView(stepBinding, step)
            }
        } else {
            // Update existing views in place for smooth animations
            for (i in 0 until binding.stepsContainer.childCount) {
                val child = binding.stepsContainer.getChildAt(i)
                val stepBinding = ItemStepBinding.bind(child)
                val step = steps[i]
                updateStepView(stepBinding, step)
            }
        }
    }

    private fun updateStepView(stepBinding: ItemStepBinding, step: ChainStepUi) {
        stepBinding.tvStepName.text = "${step.id} - ${step.name}"
        stepBinding.tvStatus.text = step.status.name
        
        // Use brand colors from resources where possible, fallback to hex.
        val colorRes = when (step.status) {
            StepStatus.PENDING -> R.color.gray
            StepStatus.RUNNING -> R.color.orange
            StepStatus.DONE -> R.color.green
            StepStatus.ERROR -> R.color.red
        }
        val color = ContextCompat.getColor(this, colorRes)
        stepBinding.tvStatus.backgroundTintList = ColorStateList.valueOf(color)

        // Output text visibility
        if (step.status == StepStatus.DONE && step.output.isNotBlank()) {
            stepBinding.tvStepOutput.visibility = View.VISIBLE
            stepBinding.tvStepOutput.text = step.output
        } else {
            stepBinding.tvStepOutput.visibility = View.GONE
        }
    }
}