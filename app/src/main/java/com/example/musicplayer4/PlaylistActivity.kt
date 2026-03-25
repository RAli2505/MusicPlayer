package com.example.musicplayer4

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.musicplayer4.databinding.ActivityPlaylistBinding
import com.example.musicplayer4.databinding.AddPlaylistDialogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class PlaylistActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPlaylistBinding
    private lateinit var adapter: PlaylistViewAdapter

    companion object{
        var songPlaylist: MusicPlaylist = MusicPlaylist()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(MainActivity.currentTheme[MainActivity.colorIndex])
        binding = ActivityPlaylistBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.playlistRV.setHasFixedSize(true)
        binding.playlistRV.setItemViewCacheSize(13)
        binding.playlistRV.layoutManager = LinearLayoutManager(this@PlaylistActivity)
        adapter = PlaylistViewAdapter(this, playlistList = songPlaylist.ref)
        binding.playlistRV.adapter = adapter
        binding.backBtnPLA.setOnClickListener { finish() }
        binding.addPlaylistBtn.setOnClickListener { customAlertDialog() }
    }
    private fun customAlertDialog(){
        val customDialog = LayoutInflater.from(this@PlaylistActivity).inflate(R.layout.add_playlist_dialog, binding.root, false)
        val binder = AddPlaylistDialogBinding.bind(customDialog)
        val builder = MaterialAlertDialogBuilder(this)
        builder.setView(customDialog)
        builder.setBackgroundInsetStart(32)
        builder.setBackgroundInsetEnd(32)
        builder.background = android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)
        val dialog = builder.create()

        binder.createBtnDialog.setOnClickListener {
            val playlistName = binder.playlistName.text
            if(playlistName != null && playlistName.isNotEmpty()) {
                addPlaylist(playlistName.toString())
            }
            dialog.dismiss()
        }
        binder.cancelBtnDialog.setOnClickListener { dialog.dismiss() }
        binder.closeBtnDialog.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }
    private fun addPlaylist(name: String){
        var playlistExists = false
        for(i in songPlaylist.ref) {
            if (name == i.name){
                playlistExists = true
                break
            }
        }
        if(playlistExists) Toast.makeText(this, "Playlist Exist!!", Toast.LENGTH_SHORT).show()
        else {
            val tempPlaylist = Playlist()
            tempPlaylist.name = name
            tempPlaylist.playlist = ArrayList()
            val calendar = Calendar.getInstance().time
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
            tempPlaylist.createdOn = sdf.format(calendar)
            songPlaylist.ref.add(tempPlaylist)
            adapter.refreshPlaylist()
        }
    }
    override fun onResume() {
        super.onResume()
        adapter.notifyDataSetChanged()
    }
}