package com.example.qla_cimol.History

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.qla_cimol.R
import com.example.qla_cimol.data.api.SupabaseApiClient
import com.example.qla_cimol.data.model.OrderModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class HistoryFragment : Fragment() {

    private lateinit var tvTotalPesanan: TextView
    private lateinit var containerHistory: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_history,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tvTotalPesanan = view.findViewById(R.id.tvTotalPesanan)
        containerHistory = view.findViewById(R.id.containerHistory)
    }

    override fun onResume() {
        super.onResume()
        loadHistoryOrders()
    }

    private fun loadHistoryOrders() {
        lifecycleScope.launch {
            try {
                val orders = SupabaseApiClient.apiService.getOrders()
                tvTotalPesanan.text = "${orders.size} Pesanan"
                containerHistory.removeAllViews()

                if (orders.isEmpty()) {
                    val tvEmpty = TextView(requireContext()).apply {
                        text = "Belum ada riwayat pesanan."
                        setTextColor(Color.parseColor("#806B77"))
                        textSize = 14f
                        setPadding(0, 16, 0, 16)
                    }
                    containerHistory.addView(tvEmpty)
                    return@launch
                }

                // Tampilkan pesanan terbaru di paling atas
                orders.reversed().forEach { order ->
                    containerHistory.addView(createHistoryCard(order))
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Gagal memuat riwayat: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun createHistoryCard(order: OrderModel): View {
        val density = resources.displayMetrics.density
        fun dp(value: Int): Int = (value * density).toInt()

        val card = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(14)
            }
        }

        // Baris Header (Ikon + Jenis Layanan)
        val headerRow = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val iconRes = when {
            order.jenis_layanan.contains("Setrika", ignoreCase = true) -> R.drawable.setrika
            order.jenis_layanan.contains("Bedcover", ignoreCase = true) -> R.drawable.express
            else -> R.drawable.mesincuci
        }

        val ivIcon = ImageView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(dp(36), dp(36))
            setImageResource(iconRes)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        val tvLayanan = TextView(requireContext()).apply {
            text = "  ${order.jenis_layanan}"
            setTextColor(Color.parseColor("#29212A"))
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
        }

        headerRow.addView(ivIcon)
        headerRow.addView(tvLayanan)
        card.addView(headerRow)

        // ID Pesanan
        val idFormatted = String.format(Locale.US, "#LE%03d", order.id ?: 0)
        val tvId = TextView(requireContext()).apply {
            text = "ID Pesanan: $idFormatted"
            setTextColor(Color.parseColor("#806B77"))
            textSize = 13f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) }
        }
        card.addView(tvId)

        // Pelanggan, Berat, & Status
        val beratVal = order.berat_kg ?: 0.0
        val tvDetail = TextView(requireContext()).apply {
            text = "Pelanggan: ${order.nama_pelanggan} • $beratVal kg (${order.status})"
            setTextColor(Color.parseColor("#806B77"))
            textSize = 13f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(5) }
        }
        card.addView(tvDetail)

        // Garis Pembatas
        val divider = View(requireContext()).apply {
            setBackgroundColor(Color.parseColor("#F3DCE7"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(1)
            ).apply { topMargin = dp(14) }
        }
        card.addView(divider)

        // Hitung Estimasi Total Harga
        val hargaPerUnit = when {
            order.jenis_layanan.contains("Setrika", ignoreCase = true) -> 10000.0
            order.jenis_layanan.contains("Bedcover", ignoreCase = true) -> 20000.0
            else -> 7000.0 // Cuci Reguler
        }
        val totalHarga = (beratVal * hargaPerUnit).toLong()
        val rupiahFormat = NumberFormat.getNumberInstance(Locale("in", "ID"))

        val tvTotal = TextView(requireContext()).apply {
            text = "Total pembayaran: Rp${rupiahFormat.format(totalHarga)}"
            setTextColor(Color.parseColor("#E91E63"))
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) }
        }
        card.addView(tvTotal)

        return card
    }
}