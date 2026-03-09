package com.example.miniprojeto

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(private val readings: List<TemperatureRecord>) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTemp: TextView = view.findViewById(R.id.tvItemTemp)
        val tvTime: TextView = view.findViewById(R.id.tvItemTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val reading = readings[position]
        val temp = reading.value
        holder.tvTemp.text = String.format(Locale.getDefault(), "%.1f°C", temp)
        
        // Aplica a cor no histórico também para manter a consistência visual
        val textColor = when {
            temp < 40.0 -> "#1976D2" // Azul
            temp < 55.0 -> "#388E3C" // Verde
            temp < 70.0 -> "#F57C00" // Laranja
            else -> "#D32F2F"        // Vermelho
        }
        holder.tvTemp.setTextColor(Color.parseColor(textColor))
        
        val sdf = SimpleDateFormat("HH:mm:ss dd/MM/yyyy", Locale.getDefault())
        holder.tvTime.text = sdf.format(Date(reading.timestamp))
    }

    override fun getItemCount() = readings.size
}
