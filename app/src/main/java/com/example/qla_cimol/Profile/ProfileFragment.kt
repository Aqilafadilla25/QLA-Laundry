package com.example.qla_cimol.Profile

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import com.example.qla_cimol.EditProfileActivity
import com.example.qla_cimol.FaqActivity
import com.example.qla_cimol.R

class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_profile,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val density = resources.displayMetrics.density
        fun dp(value: Int): Int = (value * density).toInt()

        // Mencari container LinearLayout utama di dalam fragment_profile.xml
        val rootContainer = findMainLinearLayout(view) ?: return

        val btnEditProfile = Button(requireContext()).apply {
            text = "Edit Profil Pengguna"
            setTextColor(Color.WHITE)
            backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E91E63"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(48)
            ).apply {
                topMargin = dp(16)
                marginStart = dp(20)
                marginEnd = dp(20)
            }
            setOnClickListener {
                startActivity(Intent(requireContext(), EditProfileActivity::class.java))
            }
        }

        val btnFaq = Button(requireContext()).apply {
            text = "Pusat Bantuan & FAQ"
            setTextColor(Color.parseColor("#E91E63"))
            backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FCE4EC"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(48)
            ).apply {
                topMargin = dp(10)
                bottomMargin = dp(24)
                marginStart = dp(20)
                marginEnd = dp(20)
            }
            setOnClickListener {
                startActivity(Intent(requireContext(), FaqActivity::class.java))
            }
        }

        rootContainer.addView(btnEditProfile)
        rootContainer.addView(btnFaq)
    }

    private fun findMainLinearLayout(view: View): LinearLayout? {
        if (view is LinearLayout && view.orientation == LinearLayout.VERTICAL) {
            return view
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                val found = findMainLinearLayout(view.getChildAt(i))
                if (found != null) return found
            }
        }
        return null
    }
}