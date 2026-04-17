package com.example.qrscanner.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_records")
data class ScanRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val imagePath: String,
    val timestamp: Long = System.currentTimeMillis()
)
