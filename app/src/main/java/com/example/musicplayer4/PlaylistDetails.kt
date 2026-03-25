package com.example.musicplayer4

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.example.musicplayer4.databinding.ActivityPlaylistDetailsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.GsonBuilder

class PlaylistDetails : AppCompatActivity() {
    private lateinit var binding: ActivityPlaylistDetailsBinding
    private lateinit var adapter: SongAdapter
    private lateinit var addSongsLauncher: ActivityResultLauncher<Intent>
    companion object{
        var currentPlaylistPos: Int = -1
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(MainActivity.currentTheme[MainActivity.colorIndex])
        binding = ActivityPlaylistDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        addSongsLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val selectedSongIds = result.data?.getStringArrayListExtra("SELECTED_SONGS")
                if (!selectedSongIds.isNullOrEmpty()) {
                    val allSongs = MainActivity.MusicListMA
                    val playlist = PlaylistActivity.songPlaylist.ref[currentPlaylistPos].playlist
                    val existingIds = playlist.map { it.id }.toSet()

                    val newSongs = allSongs.filter { selectedSongIds.contains(it.id) && it.id !in existingIds }

                    playlist.addAll(newSongs)

                    // Обновляем адаптер
                    adapter.refreshPlaylist()
                    adapter.notifyDataSetChanged()
                }

            }
        }
        currentPlaylistPos = intent.extras?.get("index") as Int
        try{PlaylistActivity.songPlaylist.ref[currentPlaylistPos].playlist =
            checkPlaylist(playlist = PlaylistActivity.songPlaylist.ref[currentPlaylistPos].playlist)}
        catch(e: Exception){}
        binding.playlistDetailsRV.setItemViewCacheSize(10)
        binding.playlistDetailsRV.setHasFixedSize(true)
        binding.playlistDetailsRV.layoutManager = LinearLayoutManager(this)
        adapter = SongAdapter(this, PlaylistActivity.songPlaylist.ref[currentPlaylistPos].playlist
            .map { ListItem.Song(it) } // Преобразуем Music -> ListItem.Song
            .toCollection(ArrayList()), playlistDetails = true)
        binding.playlistDetailsRV.adapter = adapter
        binding.backBtnPD.setOnClickListener { finish() }
        binding.addBtnPD.setOnClickListener {
            val intent = Intent(this, SelectionActivity::class.java)
            intent.putExtra("playlist_index", currentPlaylistPos)
            addSongsLauncher.launch(intent)
        }


        binding.removeAllPD.setOnClickListener {
            val builder = MaterialAlertDialogBuilder(this)
            builder.setTitle("Remove")
                .setMessage("Do you want to remove all songs from playlist?")
                .setPositiveButton("Yes") { dialog, _ ->
                    PlaylistActivity.songPlaylist.ref[currentPlaylistPos].playlist.clear()
                    adapter.selectedSongs.clear()
                    // Удаляем сохранённые выбранные песни из SharedPreferences
                    val sharedPref = getSharedPreferences("SELECTION_PREFS", MODE_PRIVATE)
                    val key = "SELECTED_SONGS_PLAYLIST_$currentPlaylistPos"
                    sharedPref.edit().remove(key).apply()

                    adapter.refreshPlaylist()
                    adapter.notifyDataSetChanged() // Обновляем UI
                    dialog.dismiss()
                }
                .setNegativeButton("No") { dialog, _ ->
                    dialog.dismiss()
                }
            val customDialog = builder.create()
            customDialog.show()
        }
    }
    override fun onResume() {
        super.onResume()
        binding.playlistNamePD.text = PlaylistActivity.songPlaylist.ref[currentPlaylistPos].name
        val trackCount = adapter.itemCount
        val createdOn = PlaylistActivity.songPlaylist.ref[currentPlaylistPos].createdOn
        binding.moreInfoPD.text = trackCount.toString() + " tracks  \u2022  Created " + createdOn
        if(adapter.itemCount > 0)
        {
            Glide.with(this)
                .load(PlaylistActivity.songPlaylist.ref[currentPlaylistPos].playlist[0].artUri)
                .apply(RequestOptions().placeholder(R.drawable.nota_icon).centerCrop())
                .into(binding.playlistImgPD)
        }
        adapter.notifyDataSetChanged()
        //for storing favourites data using shared preferences
        val editor = getSharedPreferences("FAVOURITES", MODE_PRIVATE).edit()
        val jsonStringPlaylist = GsonBuilder().create().toJson(PlaylistActivity.songPlaylist)
        editor.putString("MusicPlaylist", jsonStringPlaylist)
        editor.apply()
    }
}