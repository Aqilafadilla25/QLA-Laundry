package com.example.qla_cimol
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.qla_cimol.R

class PriceListActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_price_list)

        findViewById<Button>(R.id.btnBackPrice).setOnClickListener {
            finish()
        }
    }
}