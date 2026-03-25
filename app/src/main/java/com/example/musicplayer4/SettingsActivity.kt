package com.example.musicplayer4

import android.content.Context
import android.content.res.Configuration
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.example.musicplayer4.databinding.ActivitySettingsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale

class SettingsActivity : AppCompatActivity() {
    companion object{
        fun loadLocale(context: Context) {
            val sharedPref = context.getSharedPreferences("Settings", Context.MODE_PRIVATE)
            val language = sharedPref.getString("My_Lang", "en") ?: "en"
            setLocale(context, language)
        }

        fun setLocale(context: Context, lang: String) {
            val locale = Locale(lang)
            Locale.setDefault(locale)
            val config = Configuration()
            config.setLocale(locale)
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
        }
    }
    lateinit var binding: ActivitySettingsBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadLocale(this)
        setTheme(MainActivity.currentTheme[MainActivity.colorIndex])
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backBtnSettings.setOnClickListener { finish() }

        // Highlight active theme card
        updateThemeIndicator()

        binding.coolPinkTheme.setOnClickListener { saveTheme(0) }
        binding.coolBlueTheme.setOnClickListener { saveTheme(1) }

        // Language buttons
        updateLanguageIndicator()
        binding.btnEnglish.setOnClickListener { switchLanguage("en") }
        binding.btnRussian.setOnClickListener { switchLanguage("ru") }
    }

    private fun updateThemeIndicator() {
        when(MainActivity.colorIndex) {
            0 -> {
                binding.activeLabelPink.visibility = View.VISIBLE
                binding.activeLabelBlue.visibility = View.GONE
            }
            1 -> {
                binding.activeLabelPink.visibility = View.GONE
                binding.activeLabelBlue.visibility = View.VISIBLE
            }
        }
    }

    private fun updateLanguageIndicator() {
        val sharedPref = getSharedPreferences("Settings", MODE_PRIVATE)
        val currentLang = sharedPref.getString("My_Lang", "en") ?: "en"
        when(currentLang) {
            "en" -> {
                binding.checkEnglish.visibility = View.VISIBLE
                binding.radioEnglish.visibility = View.GONE
                binding.checkRussian.visibility = View.GONE
                binding.radioRussian.visibility = View.VISIBLE
            }
            "ru" -> {
                binding.checkEnglish.visibility = View.GONE
                binding.radioEnglish.visibility = View.VISIBLE
                binding.checkRussian.visibility = View.VISIBLE
                binding.radioRussian.visibility = View.GONE
            }
        }
    }

    private fun saveTheme(index: Int){
        if(MainActivity.colorIndex != index){
            val editor = getSharedPreferences("THEMES", MODE_PRIVATE).edit()
            editor.putInt("themeIndex", index)
            editor.apply()
            val builder = MaterialAlertDialogBuilder(this)
            builder.setTitle("Apply Theme")
                .setMessage("Do you want to apply theme?")
                .setPositiveButton("Yes"){ _, _ ->
                    exitApplication()
                }
                .setNegativeButton("No"){dialog, _ ->
                    dialog.dismiss()
                }
            val customDialog = builder.create()
            customDialog.show()

            setDialogBtnBackground(this, customDialog)
        }
    }

    private fun switchLanguage(lang: String) {
        val sharedPref = getSharedPreferences("Settings", MODE_PRIVATE).edit()
        sharedPref.putString("My_Lang", lang)
        sharedPref.apply()

        setLocale(this, lang)
        recreate()
    }
}
