package com.example.musicplayer4

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayer4.MainActivity.Companion.MusicListMA
import java.text.SimpleDateFormat
import java.util.Locale


class GenreFragment : Fragment() {

    private lateinit var adapter: SongAdapter
    private lateinit var recyclerView: RecyclerView
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_genre, container, false)
        recyclerView = view.findViewById(R.id.GenrerecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = SongAdapter(requireContext(), getSongList())
        recyclerView.adapter = adapter
        return view
    }
    private fun getSongList(): ArrayList<ListItem> {
        // Создаем список ListItem для адаптера
        val listItems = mutableListOf<ListItem>()

// Группируем элементы по жанру
        val groupedItems = MusicListMA.groupBy { it.genre }

// Сортируем жанры по алфавиту (или в любом другом порядке)
        val sortedGenres = groupedItems.keys.sorted()

// Создаем список ListItem с заголовками (жанрами) и элементами
        for (genre in sortedGenres) {
            val itemsForGenre = groupedItems[genre]
            if (!itemsForGenre.isNullOrEmpty()) {
                // Добавляем заголовок (жанр)
                listItems.add(ListItem.Header(genre)) // Используем ListItem.Header с жанром

                // Добавляем элементы под этим жанром
                itemsForGenre.forEach { song ->
                    listItems.add(ListItem.Song(song)) // Используем ListItem.Song
                }
            }
        }
        return ArrayList(listItems)
    }

}