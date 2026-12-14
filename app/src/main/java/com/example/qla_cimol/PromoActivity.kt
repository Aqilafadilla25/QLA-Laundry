package com.example.qla_cimol

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.qla_cimol.R

class PromoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_promo)

        findViewById<Button>(R.id.btnCopyPromo1).setOnClickListener {
            copyCode("LAUNDRY20")
        }

        findViewById<Button>(R.id.btnCopyPromo2).setOnClickListener {
            copyCode("ONGKIRFREE")
        }

        findViewById<Button>(R.id.btnBackPromo).setOnClickListener {
            finish()
        }
    }

    private fun copyCode(code: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Promo Code", code))
        Toast.makeText(this, "Kode $code berhasil disalin!", Toast.LENGTH_SHORT).show()
    }
}