package com.example.qla_cimol.Notifications

import android.content.Intent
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
import com.example.qla_cimol.TrackingActivity
import com.example.qla_cimol.data.api.SupabaseApiClient
import com.example.qla_cimol.data.model.OrderModel
import kotlinx.coroutines.launch
import java.util.Locale

class NotificationsFragment : Fragment() {

    private lateinit var containerNotifications: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_notifications,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        containerNotifications = view.findViewById(R.id.containerNotifications)
    }

    override fun onResume() {
        super.onResume()
        loadNotifications()
    }

    private fun loadNotifications() {
        lifecycleScope.launch {
            try {
                val orders = SupabaseApiClient.apiService.getOrders()
                containerNotifications.removeAllViews()

                if (orders.isEmpty()) {
                    val tvEmpty = TextView(requireContext()).apply {
                        text = "Belum ada notifikasi pesanan baru."
                        setTextColor(Color.parseColor("#806B77"))
                        textSize = 14f
                        setPadding(0, 8, 0, 16)
                    }
                    containerNotifications.addView(tvEmpty)
                    return@launch
                }

                orders.reversed().forEach { order ->
                    containerNotifications.addView(createNotificationCard(order))
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Gagal memuat notifikasi: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun createNotificationCard(order: OrderModel): View {
        val density = resources.displayMetrics.density
        fun dp(value: Int): Int = (value * density).toInt()

        val idFormatted = String.format(Locale.US, "#LE%03d", order.id ?: 0)
        val isSelesai = order.status.equals("Selesai", ignoreCase = true)
        val isDiproses = order.status.equals("Diproses", ignoreCase = true)

        val iconRes = when {
            isSelesai -> R.drawable.ceklis
            isDiproses -> R.drawable.proses
            else -> R.drawable.diterima
        }

        val judulNotif = when {
            isSelesai -> "Laundry Selesai!"
            isDiproses -> "Pesanan Sedang Diproses"
            else -> "Pesanan Berhasil Diterima"
        }

        val pesanNotif = when {
            isSelesai -> "Pesanan $idFormatted (${order.nama_pelanggan} - ${order.jenis_layanan}) sudah selesai dicuci. Terima kasih sudah menggunakan Laundry Express!"
            isDiproses -> "Pesanan $idFormatted (${order.nama_pelanggan} - ${order.jenis_layanan}) sedang dicuci dan disiapkan oleh tim kami."
            else -> "Pesanan $idFormatted (${order.nama_pelanggan} - ${order.jenis_layanan}) sudah masuk dan siap diproses."
        }

        val card = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(12)
            }
            setOnClickListener {
                val intent = Intent(requireContext(), TrackingActivity::class.java).apply {
                    putExtra("KODE_PESANAN", idFormatted)
                    putExtra("STATUS_PESANAN", order.status)
                    putExtra("JENIS_LAYANAN", order.jenis_layanan)
                }
                startActivity(intent)
            }
        }

        val ivIcon = ImageView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            setPadding(dp(4), dp(4), dp(4), dp(4))
            setImageResource(iconRes)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        val textContainer = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                marginStart = dp(12)
            }
        }

        val tvTitle = TextView(requireContext()).apply {
            text = judulNotif
            setTextColor(Color.parseColor("#29212A"))
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
        }

        val tvMessage = TextView(requireContext()).apply {
            text = pesanNotif
            setTextColor(Color.parseColor("#6D5963"))
            textSize = 13f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(5) }
        }

        val tvStatusBadge = TextView(requireContext()).apply {
            text = "Status: ${order.status} • Ketuk untuk lacak"
            setTextColor(Color.parseColor("#E91E63"))
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        }

        textContainer.addView(tvTitle)
        textContainer.addView(tvMessage)
        textContainer.addView(tvStatusBadge)

        card.addView(ivIcon)
        card.addView(textContainer)

        return card
    }
}