package com.sandeep.samplehost.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sandeep.componentanalyzer.ui.RiskGaugeView
import com.sandeep.samplehost.R
import com.sandeep.samplehost.ui.adapter.VulnerableAppAdapter
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()
    private lateinit var adapter: VulnerableAppAdapter

    private lateinit var btnScan: Button
    private lateinit var riskGaugeView: RiskGaugeView
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnScan = findViewById(R.id.btnScan)
        riskGaugeView = findViewById(R.id.riskGaugeView)
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        tvStatus = findViewById(R.id.tvStatus)

        adapter = VulnerableAppAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        btnScan.setOnClickListener {
            viewModel.startScan()
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        when (state) {
                            is MainViewModel.UiState.Idle -> {
                                progressBar.visibility = View.GONE
                                tvStatus.text = "Ready to scan"
                            }
                            is MainViewModel.UiState.Loading -> {
                                progressBar.visibility = View.VISIBLE
                                btnScan.isEnabled = false
                                tvStatus.text = "Scanning device..."
                            }
                            is MainViewModel.UiState.Success -> {
                                progressBar.visibility = View.GONE
                                btnScan.isEnabled = true
                                tvStatus.text = "Scan complete. Found ${state.apps.size} vulnerable apps."
                                adapter.submitList(state.apps)
                            }
                            is MainViewModel.UiState.Error -> {
                                progressBar.visibility = View.GONE
                                btnScan.isEnabled = true
                                tvStatus.text = "Error: ${state.message}"
                            }
                        }
                    }
                }

                launch {
                    viewModel.riskScore.collect { score ->
                        riskGaugeView.setScore(score)
                    }
                }
            }
        }
    }
}
