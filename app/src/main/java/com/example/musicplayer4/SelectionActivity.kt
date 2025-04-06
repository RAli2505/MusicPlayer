package com.example.musicplayer4

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.musicplayer4.databinding.ActivitySelectionBinding

class SelectionActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySelectionBinding
    private lateinit var adapter: SongAdapter
    private val selectedSongs = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(MainActivity.currentTheme[MainActivity.colorIndex])
        binding = ActivitySelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        loadSelectedSongs()
        binding.selectionRV.setItemViewCacheSize(30)
        binding.selectionRV.setHasFixedSize(true)
        binding.selectionRV.layoutManager = LinearLayoutManager(this)
        adapter = SongAdapter(
            context = this,
            musicList = MainActivity.MusicListMA.map { ListItem.Song(it) }.toCollection(ArrayList()),
            selectionActivity = true,
            selectedSongs = selectedSongs // <-- передаём!
        )

        binding.selectionRV.adapter = adapter
        binding.backBtnSA.setOnClickListener { finish() }
        // Сохраняем выбранные песни и возвращаем результат
        binding.saveBtnPD.setOnClickListener {
            saveSelectedSongs()
            val intent = Intent()
            intent.putStringArrayListExtra("SELECTED_SONGS", ArrayList(selectedSongs))
            setResult(RESULT_OK,intent)
            finish()
        }

        binding.cancelBtnPD.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

    }


    private fun saveSelectedSongs() {
        val sharedPref = getSharedPreferences("SELECTION_PREFS", MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putStringSet("SELECTED_SONGS", selectedSongs)
        editor.apply()
    }
    private fun loadSelectedSongs() {
        val sharedPref = getSharedPreferences("SELECTION_PREFS", MODE_PRIVATE)
        val savedSet = sharedPref.getStringSet("SELECTED_SONGS", emptySet())
        selectedSongs.clear()
        selectedSongs.addAll(savedSet ?: emptySet())
    }


}
