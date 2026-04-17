package com.example.qrscanner

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.qrscanner.database.AppDatabase
import com.example.qrscanner.database.ScanRecord
import com.example.qrscanner.databinding.ActivityDetailBinding
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import java.io.File

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var db: AppDatabase
    private var currentRecord: ScanRecord? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "QRコード詳細"

        db = AppDatabase.getDatabase(this)

        val recordId = intent.getLongExtra("record_id", -1L)
        if (recordId != -1L) {
            loadRecord(recordId)
        }

        binding.btnCopy.setOnClickListener {
            currentRecord?.let { record ->
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("QRコード内容", record.text)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(this, "コピーしました", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnOpenUrl.setOnClickListener {
            currentRecord?.let { record ->
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(record.text))
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(this, "URLを開けませんでした", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("削除確認")
                .setMessage("このスキャン履歴を削除しますか？")
                .setPositiveButton("削除") { _, _ ->
                    lifecycleScope.launch {
                        currentRecord?.let { record ->
                            db.scanDao().delete(record)
                            File(record.imagePath).delete()
                            finish()
                        }
                    }
                }
                .setNegativeButton("キャンセル", null)
                .show()
        }
    }

    private fun loadRecord(id: Long) {
        lifecycleScope.launch {
            val record = db.scanDao().getById(id)
            currentRecord = record
            withContext(Dispatchers.Main) {
                record?.let { showRecord(it) }
            }
        }
    }

    private fun showRecord(record: ScanRecord) {
        binding.tvContent.text = record.text

        val file = File(record.imagePath)
        if (file.exists()) {
            Glide.with(this).load(file).into(binding.imgQrCode)
        }

        // URLの場合のみ「開く」ボタンを表示
        val isUrl = record.text.startsWith("http://") || record.text.startsWith("https://")
        binding.btnOpenUrl.visibility = if (isUrl) View.VISIBLE else View.GONE
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
