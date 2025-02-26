package com.example.musicplayer4

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayer4.MainActivity.Companion.MusicListMA
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class DateFragment : Fragment() {
        private lateinit var adapter: SongAdapter
        private lateinit var recyclerView: RecyclerView

        @SuppressLint("MissingInflatedId")
        override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View? {
            val view = inflater.inflate(R.layout.fragment_date, container, false)
            recyclerView = view.findViewById(R.id.DaterecyclerView)
            recyclerView.layoutManager = LinearLayoutManager(requireContext())
            adapter = SongAdapter(requireContext(), getSongList())
            recyclerView.adapter = adapter
            return view
        }

        private fun getSongList(): ArrayList<ListItem> {
            // Создаем список ListItem для адаптера
            val listItems = mutableListOf<ListItem>()

// Группируем элементы по дате добавления (в формате строки)
            val groupedItems = MusicListMA.groupBy {
                // Преобразуем дату добавления в строку (например, "dd.MM.yyyy")
                SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(it.dateAdded * 1000))
            }

// Сортируем даты в обратном порядке (от новых к старым)
            val sortedDates = groupedItems.keys.sortedByDescending {
                SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).parse(it)?.time ?: 0
            }

// Создаем список ListItem с заголовками (датами) и элементами
            for (date in sortedDates) {
                val itemsForDate = groupedItems[date]
                if (!itemsForDate.isNullOrEmpty()) {
                    // Добавляем заголовок (дату)
                    listItems.add(ListItem.Header(date)) // Используем ListItem.Header с датой

                    // Добавляем элементы под этой датой
                    itemsForDate.forEach { song ->
                        listItems.add(ListItem.Song(song)) // Используем ListItem.Song
                    }
                }
            }
            return ArrayList(listItems)
        }
}