package com.example.musicplayer4

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AlphabitFragment : Fragment() {
    private lateinit var adapter: SongAdapter
    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_alphabit, container, false)
        recyclerView = view.findViewById(R.id.AlphrecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = SongAdapter(requireContext(), getSongList())
        recyclerView.adapter = adapter
        return view
    }

    private fun getSongList(): ArrayList<ListItem> {
        val listItems = mutableListOf<ListItem>()
        val groupedItems = MainActivity.MusicListMA.groupBy { it.title[0].uppercaseChar() }
        val alphabet = ('A'..'Z').toList()

        for (letter in alphabet) {
            val itemsForLetter = groupedItems[letter]
            if (!itemsForLetter.isNullOrEmpty()) {
                listItems.add(ListItem.Header(letter.toString()))
                itemsForLetter.forEach { song ->
                    listItems.add(ListItem.Song(song))
                }
            }
        }
        return ArrayList(listItems)
    }
}