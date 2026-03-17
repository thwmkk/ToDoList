package com.example.todolist.view

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todolist.databinding.ActivityStatisticsBinding
import com.example.todolist.viewmodel.AuthViewModel
import com.example.todolist.viewmodel.StatisticsViewModel
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

class StatisticsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStatisticsBinding
    private lateinit var statisticsViewModel: StatisticsViewModel
    private lateinit var authViewModel: AuthViewModel
    private lateinit var adapter: DisciplineStatAdapter
    private var userId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatisticsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        statisticsViewModel = StatisticsViewModel(this)
        authViewModel = AuthViewModel(this)
        userId = authViewModel.getCurrentUserId()

        adapter = DisciplineStatAdapter(mutableListOf())
        binding.rvDisciplineStats.layoutManager = LinearLayoutManager(this)
        binding.rvDisciplineStats.adapter = adapter

        loadStatistics()
    }

    private fun loadStatistics() {
        val stats = statisticsViewModel.getTaskStats(userId)
        val disciplineStats = statisticsViewModel.getDisciplineStats(userId)

        // Текстовые показатели
        binding.tvCompleted.text = "✅ Выполнено\n${stats.completed}"
        binding.tvOverdue.text = "❌ Просрочено\n${stats.overdue}"
        binding.tvInProgress.text = "🔄 В работе\n${stats.inProgress}"

        // Круговая диаграмма
        setupPieChart(stats)

        // Столбчатая диаграмма
        setupBarChart(disciplineStats)

        // Список дисциплин
        adapter.updateList(disciplineStats)
    }

    private fun setupPieChart(stats: StatisticsViewModel.TaskStats) {
        if (stats.total == 0) {
            binding.pieChart.setNoDataText("Нет данных")
            return
        }

        val entries = mutableListOf<PieEntry>()
        if (stats.completed > 0) entries.add(PieEntry(stats.completed.toFloat(), "Выполнено"))
        if (stats.overdue > 0) entries.add(PieEntry(stats.overdue.toFloat(), "Просрочено"))
        if (stats.inProgress > 0) entries.add(PieEntry(stats.inProgress.toFloat(), "В работе"))

        val colors = mutableListOf<Int>()
        if (stats.completed > 0) colors.add(Color.parseColor("#4CAF50"))
        if (stats.overdue > 0) colors.add(Color.parseColor("#F44336"))
        if (stats.inProgress > 0) colors.add(Color.parseColor("#2196F3"))

        val dataSet = PieDataSet(entries, "").apply {
            this.colors = colors
            valueTextSize = 14f
            valueTextColor = Color.WHITE
        }

        binding.pieChart.apply {
            data = PieData(dataSet)
            description.isEnabled = false
            legend.isEnabled = true
            setUsePercentValues(true)
            animateY(1000)
            invalidate()
        }
    }

    private fun setupBarChart(
        disciplineStats: List<StatisticsViewModel.DisciplineStats>
    ) {
        if (disciplineStats.isEmpty()) {
            binding.barChart.setNoDataText("Нет данных")
            return
        }

        val entries = disciplineStats.take(5).mapIndexed { index, stat ->
            BarEntry(index.toFloat(), stat.coefficient)
        }

        val labels = disciplineStats.take(5).map {
            if (it.discipline.name.length > 10)
                it.discipline.name.substring(0, 10) + "..."
            else it.discipline.name
        }

        val dataSet = BarDataSet(entries, "Проблемность (%)").apply {
            color = Color.parseColor("#FF5722")
            valueTextSize = 12f
        }

        binding.barChart.apply {
            data = BarData(dataSet)
            description.isEnabled = false
            xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            xAxis.granularity = 1f
            xAxis.setDrawGridLines(false)
            axisRight.isEnabled = false
            animateY(1000)
            invalidate()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}