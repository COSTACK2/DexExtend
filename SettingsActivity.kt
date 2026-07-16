package com.dexextend.app

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.dexextend.app.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private var isLoadingUi = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinners()
        loadCurrentValues()
        setupListeners()
    }

    private fun setupSpinners() {
        val qualityLabels = listOf(
            getString(R.string.quality_low),
            getString(R.string.quality_medium),
            getString(R.string.quality_high)
        )
        binding.spinnerQuality.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, qualityLabels
        )

        val resolutionLabels = listOf(
            getString(R.string.resolution_auto),
            getString(R.string.resolution_720p),
            getString(R.string.resolution_1080p),
            getString(R.string.resolution_1440p)
        )
        binding.spinnerResolution.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, resolutionLabels
        )
    }

    private fun loadCurrentValues() {
        isLoadingUi = true
        with(Prefs) {
            binding.switchAutoHdmi.isChecked = autoActivateOnHdmi
            binding.switchKeepRunning.isChecked = keepRunningInBackground
            binding.switchLowLatency.isChecked = lowLatencyPriority
            binding.switchHighRefresh.isChecked = useHighestRefreshRate

            when (displayMode) {
                DisplayMode.ESPELHADO -> binding.radioMirror.isChecked = true
                DisplayMode.ESTENDIDO -> binding.radioExtend.isChecked = true
            }

            binding.spinnerQuality.setSelection(
                when (imageQuality) {
                    ImageQuality.BAIXA -> 0
                    ImageQuality.MEDIA -> 1
                    ImageQuality.ALTA -> 2
                }
            )

            binding.spinnerResolution.setSelection(
                when (outputResolution) {
                    OutputResolution.AUTO -> 0
                    OutputResolution.HD_720P -> 1
                    OutputResolution.FULL_HD_1080P -> 2
                    OutputResolution.QHD_1440P -> 3
                }
            )
        }
        isLoadingUi = false
    }

    private fun setupListeners() {
        binding.switchAutoHdmi.setOnCheckedChangeListener { _, checked ->
            with(Prefs) { autoActivateOnHdmi = checked }
        }
        binding.switchKeepRunning.setOnCheckedChangeListener { _, checked ->
            with(Prefs) { keepRunningInBackground = checked }
        }
        binding.switchLowLatency.setOnCheckedChangeListener { _, checked ->
            with(Prefs) { lowLatencyPriority = checked }
        }
        binding.switchHighRefresh.setOnCheckedChangeListener { _, checked ->
            with(Prefs) { useHighestRefreshRate = checked }
        }

        binding.radioGroupMode.setOnCheckedChangeListener { _, checkedId ->
            if (isLoadingUi) return@setOnCheckedChangeListener
            val mode = if (checkedId == binding.radioMirror.id) DisplayMode.ESPELHADO else DisplayMode.ESTENDIDO
            with(Prefs) { displayMode = mode }
        }

        binding.spinnerQuality.onItemSelectedListener = simpleSelectionListener { position ->
            val quality = when (position) {
                0 -> ImageQuality.BAIXA
                2 -> ImageQuality.ALTA
                else -> ImageQuality.MEDIA
            }
            with(Prefs) { imageQuality = quality }
        }

        binding.spinnerResolution.onItemSelectedListener = simpleSelectionListener { position ->
            val resolution = when (position) {
                1 -> OutputResolution.HD_720P
                2 -> OutputResolution.FULL_HD_1080P
                3 -> OutputResolution.QHD_1440P
                else -> OutputResolution.AUTO
            }
            with(Prefs) { outputResolution = resolution }
        }
    }

    private fun simpleSelectionListener(onSelected: (Int) -> Unit) =
        object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: android.widget.AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                if (!isLoadingUi) onSelected(position)
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
        }
}
