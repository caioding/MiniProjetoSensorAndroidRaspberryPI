package com.example.miniprojeto

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import java.io.File
import java.io.IOException
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var tvTemperature: TextView
    private lateinit var btnHistory: Button
    private lateinit var mainLayout: ConstraintLayout
    private lateinit var dbHelper: DatabaseHelper
    private val handler = Handler(Looper.getMainLooper())
    private val TAG = "TempMonitor"

    private val updateInterval = 2000L // 2 segundos

    private val temperatureRunnable = object : Runnable {
        override fun run() {
            updateTemperature()
            handler.postDelayed(this, updateInterval)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        mainLayout = findViewById(R.id.main)
        tvTemperature = findViewById(R.id.tvTemperature)
        btnHistory = findViewById(R.id.btnHistory)
        dbHelper = DatabaseHelper(this)

        btnHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }
        
        Log.d(TAG, "MainActivity Iniciada")
    }

    override fun onResume() {
        super.onResume()
        handler.post(temperatureRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(temperatureRunnable)
    }

    private fun updateTemperature() {
        val tempRaw = readTemperatureFromFile()
        if (tempRaw != null) {
            val tempCelsius = tempRaw / 1000.0
            val formattedTemp = String.format(Locale.getDefault(), "%.1f°C", tempCelsius)
            tvTemperature.text = formattedTemp
            
            updateUIBasedOnTemperature(tempCelsius)
            
            // Salva no banco de dados
            dbHelper.insertReading(tempCelsius, System.currentTimeMillis())
            Log.d(TAG, "Leitura do Sensor: $formattedTemp")
        } else {
            tvTemperature.text = "Erro"
            Log.e(TAG, "Falha ao ler o arquivo de temperatura")
        }
    }

    private fun updateUIBasedOnTemperature(temp: Double) {
        val color = when {
            temp < 40.0 -> "#E3F2FD" // Azul claro (Frio)
            temp < 55.0 -> "#E8F5E9" // Verde claro (Normal)
            temp < 70.0 -> "#FFF3E0" // Laranja claro (Quente)
            else -> "#FFEBEE"        // Vermelho claro (Muito Quente)
        }
        mainLayout.setBackgroundColor(Color.parseColor(color))
        
        // Também mudar a cor do texto para dar mais destaque
        val textColor = when {
            temp < 40.0 -> "#1976D2" // Azul
            temp < 55.0 -> "#388E3C" // Verde
            temp < 70.0 -> "#F57C00" // Laranja
            else -> "#D32F2F"        // Vermelho
        }
        tvTemperature.textColor = Color.parseColor(textColor)
    }

    // Extensão para facilitar a mudança de cor do texto se necessário ou apenas setTextColor direto
    private var TextView.textColor: Int
        get() = currentTextColor
        set(value) = setTextColor(value)

    private fun readTemperatureFromFile(): Int? {
        return try {
            val file = File("/sys/class/thermal/thermal_zone0/temp")
            if (file.exists()) {
                val tempStr = file.readText().trim()
                tempStr.toIntOrNull()
            } else {
                // Mock para testes se o arquivo não existir (ambiente de desenvolvimento)
                (35000..85000).random()
            }
        } catch (e: IOException) {
            Log.e(TAG, "Erro de E/S ao ler temperatura", e)
            null
        } catch (e: Exception) {
            Log.e(TAG, "Erro inesperado", e)
            null
        }
    }
}
