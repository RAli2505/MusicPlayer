package com.example.musicplayer4

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.musicplayer4.databinding.ActivityAuditionHistoryBinding
import com.example.musicplayer4.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AuditionHistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAuditionHistoryBinding
    private lateinit var songAdapter: SongAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(MainActivity.currentTheme[MainActivity.colorIndex])
        binding = ActivityAuditionHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.backBtnAHA.setOnClickListener{
            finish()
        }
        // Создаем список ListItem для адаптера
        val listItems = mutableListOf<ListItem>()

// Группируем элементы по дате последнего прослушивания
        val groupedItems = MainActivity.MusicListMA.groupBy { song ->
            // Получаем время последнего прослушивания
            val lastListenTime = getLastListenTime(this,song.id)

            // Если время есть, преобразуем его в строку с точностью до минуты
            if (lastListenTime > 0) {
                SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(lastListenTime))
            } else {
                // Если время отсутствует, используем текущую дату и время
                SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
            }
        }

// Сортируем даты в обратном порядке (от новых к старым)
        val sortedDates = groupedItems.keys.sortedByDescending { dateString ->
            SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).parse(dateString)?.time ?: 0
        }

// Создаем список ListItem с заголовками (датами и временем) и элементами
        for (date in sortedDates) {
            val itemsForDate = groupedItems[date]
            if (!itemsForDate.isNullOrEmpty()) {
                // Добавляем заголовок (дату и время)
                listItems.add(ListItem.Header(date)) // Используем ListItem.Header с датой и временем

                // Добавляем элементы под этой датой
                itemsForDate.forEach { song ->
                    listItems.add(ListItem.Song(song)) // Используем ListItem.Song
                }
            }
        }

// Настройка RecyclerView
        binding.auditionHistoryRW.setHasFixedSize(true)
        binding.auditionHistoryRW.setItemViewCacheSize(13)
        binding.auditionHistoryRW.layoutManager = LinearLayoutManager(this@AuditionHistoryActivity)

// Передаем отсортированный список в адаптер
        val adapter = SongAdapter(this, ArrayList(listItems), playlistDetails = false, selectionActivity = false)
        binding.auditionHistoryRW.adapter = adapter
    }
    fun getLastListenTime(context: Context, songId: String): Long {
        val sharedPreferences = context.getSharedPreferences("MusicPrefs", Context.MODE_PRIVATE)
        return sharedPreferences.getLong("last_listen_time_$songId", 0) // Если нет значения, возвращаем 0
    }

}