package com.example.musicplayer4

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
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
        supportActionBar?.title = "Settings"
        when(MainActivity.colorIndex){
            0 -> binding.coolPinkTheme.setBackgroundColor(Color.YELLOW)
            1 -> binding.coolBlueTheme.setBackgroundColor(Color.YELLOW)
        }
        binding.coolPinkTheme.setOnClickListener { saveTheme(0) }
        binding.coolBlueTheme.setOnClickListener { saveTheme(1) }
        // Обработчики смены языка
        binding.btnEnglish.setOnClickListener { switchLanguage("en") }
        binding.btnRussian.setOnClickListener { switchLanguage("ru") }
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

        setLocale(this,lang) // Применяем новый язык
        recreate() // Перезапускаем активность для обновления UI
    }


}