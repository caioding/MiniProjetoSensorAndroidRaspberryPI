package com.example.miniprojeto

import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistoryActivity : AppCompatActivity() {

    private lateinit var rvHistory: RecyclerView
    private lateinit var btnBack: ImageButton
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        rvHistory = findViewById(R.id.rvHistory)
        btnBack = findViewById(R.id.btnBack)
        dbHelper = DatabaseHelper(this)

        btnBack.setOnClickListener {
            // Fecha a Activity atual e volta para a anterior (MainActivity)
            finish()
        }

        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        val readings = dbHelper.getAllReadings()
        val adapter = HistoryAdapter(readings)
        rvHistory.layoutManager = LinearLayoutManager(this)
        rvHistory.adapter = adapter
    }
}
