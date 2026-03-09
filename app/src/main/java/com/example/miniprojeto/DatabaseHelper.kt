package com.example.miniprojeto

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "TemperatureDB"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "readings"
        private const val COLUMN_ID = "id"
        private const val COLUMN_VALUE = "value"
        private const val COLUMN_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = ("CREATE TABLE $TABLE_NAME ("
                + "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COLUMN_VALUE REAL, "
                + "$COLUMN_TIMESTAMP INTEGER)")
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertReading(value: Double, timestamp: Long) {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_VALUE, value)
        values.put(COLUMN_TIMESTAMP, timestamp)
        db.insert(TABLE_NAME, null, values)
        db.close()
    }

    fun getAllReadings(): List<TemperatureRecord> {
        val readings = mutableListOf<TemperatureRecord>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME ORDER BY $COLUMN_TIMESTAMP DESC", null)

        if (cursor.moveToFirst()) {
            do {
                val record = TemperatureRecord(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_VALUE)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP))
                )
                readings.add(record)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return readings
    }
}
