package com.example.musicplayer4

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.example.musicplayer4.databinding.HeaderViewBinding
import com.example.musicplayer4.databinding.MusicViewBinding
import com.google.gson.GsonBuilder
import androidx.core.view.ViewCompat

class SongAdapter(
    private val context: Context,
    private var musicList: ArrayList<ListItem>, // Используем List<ListItem> вместо ArrayList<Music>
    private val playlistDetails: Boolean = false,
    private val selectionActivity: Boolean = false,
    val selectedSongs: MutableSet<String> = mutableSetOf() // <-- сюда передаём
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_SONG = 1
    }

    // ViewHolder для заголовка
    class HeaderHolder(binding: HeaderViewBinding) : RecyclerView.ViewHolder(binding.root) {
        val title: TextView = binding.headerText
    }

    // ViewHolder для песни
    class SongHolder(binding: MusicViewBinding) : RecyclerView.ViewHolder(binding.root) {
        val title: TextView = binding.songNameMV
        val artist: TextView = binding.songArtistMV
        val image: ImageView = binding.imageMV
        val duration: TextView = binding.songDuration
        val root: View = binding.root
        val options:ImageView = binding.icMoreVertical
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_HEADER -> {
                val binding = HeaderViewBinding.inflate(LayoutInflater.from(context), parent, false)
                HeaderHolder(binding)
            }
            else -> {
                val binding = MusicViewBinding.inflate(LayoutInflater.from(context), parent, false)
                SongHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeaderHolder -> {
                val header = musicList[position] as ListItem.Header
                holder.title.text = header.letter
            }

            is SongHolder -> {
                val song = (musicList[position] as ListItem.Song).music
                holder.title.text = song.title
                holder.artist.text = song.artist
                holder.duration.text = formatDuration(song.duration)


                Glide.with(context)
                    .load(song.artUri)
                    .apply(RequestOptions().placeholder(R.drawable.nota_icon).centerCrop())
                    .into(holder.image)

                holder.options.setOnClickListener { view ->
                    val popupMenu = PopupMenu(view.context, view)
                    popupMenu.menuInflater.inflate(R.menu.song_options_menu, popupMenu.menu)
                    if (view.context is PlaylistDetails) {
                        popupMenu.menu.findItem(R.id.remove_from_playlist).isVisible = true
                        popupMenu.menu.findItem(R.id.add_to_playlist).isVisible = false
                    } else {
                        popupMenu.menu.findItem(R.id.remove_from_playlist).isVisible = false
                        popupMenu.menu.findItem(R.id.add_to_playlist).isVisible = true
                    }

                    popupMenu.setOnMenuItemClickListener { item ->
                        when (item.itemId) {
                            R.id.add_to_playlist -> {
                                addToPlaylist(view.context, song)
                                true
                            }
                            R.id.remove_from_playlist -> {
                                removeFromPlaylist(song)
                                true
                            }
                            else -> false
                        }
                    }
                    popupMenu.show()
                }

                val songIndex = getSongIndexInMusicList(song)

                when {
                    playlistDetails -> {
                        holder.root.setOnClickListener {
                            sendIntent(ref = "PlaylistDetailsAdapter", pos = songIndex)
                            saveLastListenTime(song.id)
                        }
                    }
                    selectionActivity -> {
                        if (selectedSongs.contains(song.id)) {
                            holder.root.setBackgroundColor(ContextCompat.getColor(context, R.color.black))
                        } else {
                            selectedSongs.remove(song.id)
                            val typedValue = TypedValue()
                            context.theme.resolveAttribute(
                                com.google.android.material.R.attr.colorPrimaryVariant,  // или R.attr.colorPrimaryVariant
                                typedValue,
                                true
                            )
                            holder.root.setBackgroundColor(typedValue.data)
                        }
                        holder.root.setOnClickListener {
                            if (addSong(song)) {
                                selectedSongs.add(song.id)
                                holder.root.setBackgroundColor(ContextCompat.getColor(context, R.color.black))
                            } else {
                                selectedSongs.remove(song.id)
                                val typedValue = TypedValue()
                                context.theme.resolveAttribute(
                                    com.google.android.material.R.attr.colorPrimaryVariant,  // или R.attr.colorPrimaryVariant
                                    typedValue,
                                    true
                                )
                                holder.root.setBackgroundColor(typedValue.data)
                            }
                            saveLastListenTime(song.id)
                        }
                    }
                    else -> {
                        holder.root.setOnClickListener {
                            when {
                                song.id == PlayerActivity.nowPlayingId ->
                                    sendIntent(ref = "NowPlaying", pos = PlayerActivity.songPosition)
                                else -> sendIntent(ref = "MusicAdapter", pos = songIndex)
                            }
                            saveLastListenTime(song.id)
                        }
                    }
                }
            }
        }
    }




    override fun getItemViewType(position: Int): Int {
        return when (musicList[position]) {
            is ListItem.Header -> TYPE_HEADER
            is ListItem.Song -> TYPE_SONG
        }
    }


    override fun getItemCount(): Int {
        return musicList.size
    }

    fun saveLastListenTime(songId: String) {
        val sharedPreferences = context.getSharedPreferences("MusicPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putLong("last_listen_time_$songId", System.currentTimeMillis()) // Сохраняем текущее время
        editor.apply()
    }
    fun refreshPlaylist(){
        musicList = ArrayList()
        // Преобразуем список Music в ListItem.Song и создаём новый ArrayList
        musicList = PlaylistActivity.songPlaylist.ref[PlaylistDetails.currentPlaylistPos].playlist
            .map { ListItem.Song(it) } // Преобразуем Music -> ListItem.Song
            .toCollection(ArrayList()) // Преобразуем в ArrayList<ListItem>
        notifyDataSetChanged()
    }
    private fun sendIntent(ref: String, pos: Int){
            val intent = Intent(context, PlayerActivity::class.java)
            intent.putExtra("index", pos)
            intent.putExtra("class", ref)
            ContextCompat.startActivity(context, intent, null)
    }
    private fun addSong(song: Music): Boolean{
        PlaylistActivity.songPlaylist.ref[PlaylistDetails.currentPlaylistPos].playlist.forEachIndexed { index, music ->
            if(song.id == music.id){
                PlaylistActivity.songPlaylist.ref[PlaylistDetails.currentPlaylistPos].playlist.removeAt(index)
                return false
            }
        }
        PlaylistActivity.songPlaylist.ref[PlaylistDetails.currentPlaylistPos].playlist.add(song)
        return true
    }
    private fun addToPlaylist(context: Context, song: Music) {
        val playlists = getPlaylists()

        if (playlists.isEmpty()) {
            Toast.makeText(context, "Нет доступных плейлистов", Toast.LENGTH_SHORT).show()
            return
        }

        val playlistNames = playlists.map { it.name }.toTypedArray()

        AlertDialog.Builder(context)
            .setTitle("Выберите плейлист")
            .setItems(playlistNames) { _, which ->
                val selectedPlaylist = playlists[which]
                val playlist = selectedPlaylist.playlist

                // Проверяем, есть ли песня с таким же id в плейлисте
                val existingSong = playlist.firstOrNull { it.id == song.id }

                if (existingSong != null) {
                    // Если песня уже есть, уведомляем пользователя
                    Toast.makeText(context, "Песня уже есть в плейлисте ${selectedPlaylist.name}", Toast.LENGTH_SHORT).show()
                } else {
                    // Если песни нет, добавляем её
                    playlist.add(song)
                    Toast.makeText(context, "Добавлено в ${selectedPlaylist.name}", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }



    private fun getPlaylists(): ArrayList<Playlist> {
        return PlaylistActivity.songPlaylist.ref // Или откуда вы получаете плейлисты
    }
    private fun getSongIndexInMusicList(song: Music): Int {
        return MainActivity.MusicListMA.indexOfFirst { it.id == song.id }
    }
    fun updateFavourites(newList: ArrayList<Music>){
        musicList = ArrayList()
        musicList.addAll(newList.map { ListItem.Song(it) } // Преобразуем Music -> ListItem.Song
            .toCollection(ArrayList()))
        notifyDataSetChanged()
    }
    private fun removeFromPlaylist(song: Music) {
        val iterator = musicList.iterator()
        while (iterator.hasNext()) {
            val item = iterator.next()
            if (item is ListItem.Song && item.music.id == song.id) {
                iterator.remove()
                notifyDataSetChanged()

                // Обновляем данные в `PlaylistActivity.songPlaylist`
                PlaylistActivity.songPlaylist.ref[PlaylistDetails.currentPlaylistPos].playlist =
                    musicList.map { (it as ListItem.Song).music } as ArrayList<Music>

                // Сохраняем обновленные данные
                savePlaylistToPreferences()
                return
            }
        }
    }

    // Функция сохранения данных плейлиста в SharedPreferences
    private fun savePlaylistToPreferences() {
        val editor = context.getSharedPreferences("FAVOURITES", Context.MODE_PRIVATE).edit()
        val jsonStringPlaylist = GsonBuilder().create().toJson(PlaylistActivity.songPlaylist)
        editor.putString("MusicPlaylist", jsonStringPlaylist)
        editor.apply()
    }



}