package com.example.qla_cimol

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.qla_cimol.R

class EditProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        val etName = findViewById<EditText>(R.id.etEditName)
        val etPhone = findViewById<EditText>(R.id.etEditPhone)
        val etAddress = findViewById<EditText>(R.id.etEditAddress)

        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        etName.setText(prefs.getString("username", "Aqila"))
        etPhone.setText(prefs.getString("phone", "08123456789"))
        etAddress.setText(prefs.getString("address", "Jl. Garuda Sakti, Pekanbaru"))

        findViewById<Button>(R.id.btnSaveProfile).setOnClickListener {
            prefs.edit()
                .putString("username", etName.text.toString())
                .putString("phone", etPhone.text.toString())
                .putString("address", etAddress.text.toString())
                .apply()

            Toast.makeText(this, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}