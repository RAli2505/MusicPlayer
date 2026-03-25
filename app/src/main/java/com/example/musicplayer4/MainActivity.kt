package com.example.musicplayer4

import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.TypedValue
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import com.example.musicplayer4.databinding.ActivityMainBinding
import com.google.android.material.button.MaterialButton
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File

class MainActivity : AppCompatActivity(){
    private lateinit var binding: ActivityMainBinding

    companion object{
        lateinit var MusicListMA : ArrayList<Music>
        val sortingList = arrayOf(
            MediaStore.Audio.Media.DATE_ADDED + " DESC", MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.SIZE + " DESC")
        var colorIndex: Int = 0
        val currentTheme = arrayOf(
            R.style.coolPink,
            R.style.coolBlue
        )
        var sortOrder: Int = 0
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SettingsActivity.loadLocale(this)
        requestRuntimePermission()
        val themeEditor = getSharedPreferences("THEMES", MODE_PRIVATE)
        colorIndex = themeEditor.getInt("themeIndex", 0)
        setTheme(currentTheme[colorIndex])
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Load initial fragment
        if (savedInstanceState == null) {
            replaceFragment(AlphabetFragment())
        }

        // Menu icon -> drawer
        binding.menuIcon.setOnClickListener {
            if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                binding.drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                binding.drawerLayout.openDrawer(GravityCompat.START)
            }
        }

        // Dark theme warning
        if(colorIndex == 4 && resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_NO)
            Toast.makeText(this, "Black Theme Works Best in Dark Mode!!", Toast.LENGTH_LONG).show()

        MusicListMA = getAllAudio()

        FavouriteActivity.favouriteSongs = ArrayList()
        val editor = getSharedPreferences("FAVOURITES", MODE_PRIVATE)
        val jsonString = editor.getString("FavouriteSongs", null)
        val typeToken = object : TypeToken<ArrayList<Music>>(){}.type
        if(jsonString != null){
            val data: ArrayList<Music> = GsonBuilder().create().fromJson(jsonString, typeToken)
            FavouriteActivity.favouriteSongs.addAll(data)
        }
        PlaylistActivity.songPlaylist = MusicPlaylist()
        val jsonStringPlaylist = editor.getString("MusicPlaylist", null)
        if(jsonStringPlaylist != null){
            val dataPlaylist: MusicPlaylist = GsonBuilder().create().fromJson(jsonStringPlaylist, MusicPlaylist::class.java)
            PlaylistActivity.songPlaylist = dataPlaylist
        }

        // Navigation drawer
        binding.navView.setNavigationItemSelectedListener{
            when(it.itemId)
            {
              R.id.ic_playlist -> startActivity(Intent(this@MainActivity, PlaylistActivity::class.java))
              R.id.ic_settings -> startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
                R.id.ic_audition_history -> startActivity(Intent(this@MainActivity, AuditionHistoryActivity::class.java))
                R.id.ic_favourite -> startActivity(Intent(this@MainActivity, FavouriteActivity::class.java))
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        // Filter chips
        setupChips()
    }

    private fun setupChips() {
        val chips = listOf(binding.chipAlphabetical, binding.chipGenre, binding.chipDate)

        fun selectChip(selected: MaterialButton) {
            val activeBgColor = resolveThemeColor(R.attr.primaryContainerColor)
            val activeTxtColor = resolveThemeColor(R.attr.onPrimaryContainer)
            val inactiveBgColor = resolveThemeColor(R.attr.surfaceContainerHigh)
            val inactiveTxtColor = resolveThemeColor(R.attr.secondaryText)

            chips.forEach { chip ->
                if (chip == selected) {
                    chip.backgroundTintList = ColorStateList.valueOf(activeBgColor)
                    chip.setTextColor(activeTxtColor)
                } else {
                    chip.backgroundTintList = ColorStateList.valueOf(inactiveBgColor)
                    chip.setTextColor(inactiveTxtColor)
                }
            }
        }

        binding.chipAlphabetical.setOnClickListener {
            selectChip(binding.chipAlphabetical)
            replaceFragment(AlphabetFragment())
        }
        binding.chipGenre.setOnClickListener {
            selectChip(binding.chipGenre)
            replaceFragment(GenreFragment())
        }
        binding.chipDate.setOnClickListener {
            selectChip(binding.chipDate)
            replaceFragment(DateFragment())
        }
    }

    private fun resolveThemeColor(attrId: Int): Int {
        val typedValue = TypedValue()
        theme.resolveAttribute(attrId, typedValue, true)
        return typedValue.data
    }

    private fun requestRuntimePermission() :Boolean{
        if(Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU){
            if(ActivityCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE), 13)
                return false
            }
        }else{
            if(ActivityCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.READ_MEDIA_AUDIO), 13)
                return false
            }
        }

        return true
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if(requestCode == 13){
            if(grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                Toast.makeText(this, "Permission Granted", Toast.LENGTH_SHORT).show()
            }
            else ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.WRITE_EXTERNAL_STORAGE), 13)
        }
    }
    private fun getAllAudio(): ArrayList<Music> {
        val tempList = ArrayList<Music>()

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.MIME_TYPE} LIKE 'audio/%'"

        val projection = mutableListOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.ALBUM_ID
        )

        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
            projection.add(MediaStore.Audio.Media.GENRE)
        }

        val cursor = this.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection.toTypedArray(),
            selection,
            null,
            sortingList[sortOrder],
            null
        )

        cursor?.use {
            val idIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val albumIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val artistIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val dataIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val durationIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val albumIdIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val dateAddedIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val genreIndex = if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) it.getColumnIndexOrThrow(MediaStore.Audio.Media.GENRE) else -1

            while (it.moveToNext()) {
                val titleC = it.getString(titleIndex) ?: "Unknown"
                val idC = it.getString(idIndex) ?: "Unknown"
                val albumC = it.getString(albumIndex) ?: "Unknown"
                val artistC = it.getString(artistIndex) ?: "Unknown"
                val pathC = it.getString(dataIndex)
                val durationC = it.getLong(durationIndex)
                val albumIdC = it.getLong(albumIdIndex).toString()
                val dateAddC = it.getLong(dateAddedIndex)
                val genreC = if (genreIndex != -1) it.getString(genreIndex) ?: "Unknown" else "Unknown"

                val uri = Uri.parse("content://media/external/audio/albumart")
                val artUriC = Uri.withAppendedPath(uri, albumIdC).toString()

                if (durationC > 0 && File(pathC).exists()) {
                    tempList.add(
                        Music(
                            id = idC,
                            title = titleC,
                            album = albumC,
                            artist = artistC,
                            path = pathC,
                            duration = durationC,
                            artUri = artUriC,
                            genre = genreC,
                            dateAdded = dateAddC
                        )
                    )
                }
            }
        }

        return tempList
    }

    override fun onResume() {
        super.onResume()
        val editor = getSharedPreferences("FAVOURITES", MODE_PRIVATE).edit()
        val jsonString = GsonBuilder().create().toJson(FavouriteActivity.favouriteSongs)
        editor.putString("FavouriteSongs", jsonString)
        val jsonStringPlaylist = GsonBuilder().create().toJson(PlaylistActivity.songPlaylist)
        editor.putString("MusicPlaylist", jsonStringPlaylist)
        editor.apply()
    }
    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
