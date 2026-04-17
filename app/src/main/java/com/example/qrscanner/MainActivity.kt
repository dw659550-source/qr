package com.example.qrscanner

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.qrscanner.database.AppDatabase
import com.example.qrscanner.database.ScanRecord
import com.example.qrscanner.databinding.ActivityMainBinding
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanIntentResult
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: AppDatabase

    // QRスキャン結果を受け取るランチャー
    private val barcodeLauncher = registerForActivityResult(ScanContract()) { result: ScanIntentResult ->
        if (result.contents != null) {
            saveScanResult(result.contents)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)

        binding.btnScan.setOnClickListener {
            startQRScan()
        }

        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    private fun startQRScan() {
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("QRコードをカメラに向けてください")
            setCameraId(0)
            setBeepEnabled(true)
            setOrientationLocked(false)
        }
        barcodeLauncher.launch(options)
    }

    private fun saveScanResult(text: String) {
        lifecycleScope.launch {
            // QRコード画像を生成して保存
            val bitmap = generateQRCodeBitmap(text)
            val imagePath = saveImageToStorage(bitmap)

            // データベースに保存
            val record = ScanRecord(text = text, imagePath = imagePath)
            db.scanDao().insert(record)

            withContext(Dispatchers.Main) {
                showResultDialog(text)
            }
        }
    }

    private fun generateQRCodeBitmap(text: String): Bitmap {
        val encoder = BarcodeEncoder()
        return encoder.encodeBitmap(text, BarcodeFormat.QR_CODE, 512, 512)
    }

    private suspend fun saveImageToStorage(bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val filename = "qr_${System.currentTimeMillis()}.png"
        val file = File(filesDir, filename)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        file.absolutePath
    }

    private fun showResultDialog(text: String) {
        AlertDialog.Builder(this)
            .setTitle("スキャン完了！")
            .setMessage(text)
            .setPositiveButton("閉じる") { dialog, _ -> dialog.dismiss() }
            .setNeutralButton("履歴を見る") { dialog, _ ->
                dialog.dismiss()
                startActivity(Intent(this, HistoryActivity::class.java))
            }
            .show()
    }
}
