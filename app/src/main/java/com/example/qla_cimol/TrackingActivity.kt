package com.example.qla_cimol

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TrackingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tracking)

        val kodePesanan = intent.getStringExtra("KODE_PESANAN") ?: "#LE008"
        val statusPesanan = intent.getStringExtra("STATUS_PESANAN") ?: "Diproses"
        val jenisLayanan = intent.getStringExtra("JENIS_LAYANAN") ?: "Cuci Reguler"

        val tvKode = findViewById<TextView>(R.id.tvKodePesanan)
        val tvEstimasi = findViewById<TextView>(R.id.tvEstimasiSelesai)
        val progressBar = findViewById<ProgressBar>(R.id.progressTracking)
        val tvStep3 = findViewById<TextView>(R.id.tvStep3)
        val tvStep4 = findViewById<TextView>(R.id.tvStep4)

        tvKode.text = "Kode Pesanan: $kodePesanan ($jenisLayanan)"

        if (statusPesanan.equals("Selesai", ignoreCase = true)) {
            tvEstimasi.text = "Status: Selesai & Telah Diterima"
            progressBar.progress = 100
            tvStep3.text = "✅ 3. Proses Setrika & Pengemasan Selesai"
            tvStep3.setTextColor(Color.parseColor("#2E7D32"))
            tvStep4.text = "✅ 4. Pesanan Selesai / Sudah Diantar"
            tvStep4.setTextColor(Color.parseColor("#2E7D32"))
        } else if (statusPesanan.equals("Diproses", ignoreCase = true)) {
            tvEstimasi.text = hitungEstimasiSelesai(jenisLayanan)
            progressBar.progress = 65
        } else {
            tvEstimasi.text = "${hitungEstimasiSelesai(jenisLayanan)} (Menunggu Antrean)"
            progressBar.progress = 25
            tvStep3.text = "⏳ 3. Menunggu Proses Setrika"
            tvStep3.setTextColor(Color.parseColor("#9E9E9E"))
        }

        findViewById<Button>(R.id.btnBackTracking).setOnClickListener {
            finish()
        }
    }

    private fun hitungEstimasiSelesai(jenisLayanan: String): String {
        val calendar = Calendar.getInstance()
        val formatTanggal = SimpleDateFormat("EEEE, dd MMM • HH:mm", Locale("id", "ID"))

        return when {
            jenisLayanan.contains("Express", ignoreCase = true) -> {
                calendar.add(Calendar.HOUR_OF_DAY, 4) // Selesai 4 jam dari sekarang
                "Estimasi Selesai: Hari ini, ${SimpleDateFormat("HH:mm", Locale.US).format(calendar.time)} WIB (Kilat 4 Jam)"
            }
            jenisLayanan.contains("Setrika", ignoreCase = true) -> {
                calendar.add(Calendar.DAY_OF_YEAR, 2) // Selesai 2 hari lagi
                "Estimasi Selesai: ${formatTanggal.format(calendar.time)} WIB (2 Hari)"
            }
            jenisLayanan.contains("Bedcover", ignoreCase = true) -> {
                calendar.add(Calendar.DAY_OF_YEAR, 3) // Selesai 3 hari lagi
                "Estimasi Selesai: ${formatTanggal.format(calendar.time)} WIB (3 Hari)"
            }
            else -> {
                // Cuci Reguler / Cuci Kering (2-3 hari)
                calendar.add(Calendar.DAY_OF_YEAR, 2)
                "Estimasi Selesai: ${formatTanggal.format(calendar.time)} WIB (Reguler)"
            }
        }
    }
}