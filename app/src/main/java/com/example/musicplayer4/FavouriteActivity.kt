package com.example.musicplayer4

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.musicplayer4.databinding.ActivityFavouriteBinding

class FavouriteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavouriteBinding
    private lateinit var adapter: SongAdapter

    companion object {
        var favouriteSongs: ArrayList<Music> = ArrayList()
        var favouritesChanged: Boolean = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(MainActivity.currentTheme[MainActivity.colorIndex])
        binding = ActivityFavouriteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        favouriteSongs = checkPlaylist(favouriteSongs)
        binding.backBtnFA.setOnClickListener { finish() }
        binding.favouriteRV.setHasFixedSize(true)
        binding.favouriteRV.setItemViewCacheSize(13)
        binding.favouriteRV.layoutManager = LinearLayoutManager(this)
        adapter = SongAdapter(this, favouriteSongs.map { ListItem.Song(it) } // Преобразуем Music -> ListItem.Song
            .toCollection(ArrayList()))
        binding.favouriteRV.adapter = adapter

        favouritesChanged = false

        updateTrackCount()
        if (favouriteSongs.isNotEmpty()) binding.instructionFV.visibility = View.GONE

    }

    private fun updateTrackCount() {
        binding.trackCountFA.text = favouriteSongs.size.toString() + " Tracks"
    }

    override fun onResume() {
        super.onResume()
        if (favouritesChanged) {
            adapter.updateFavourites(favouriteSongs)
            favouritesChanged = false
        }
    }
}