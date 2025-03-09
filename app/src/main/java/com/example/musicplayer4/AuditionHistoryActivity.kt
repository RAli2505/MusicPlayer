package com.example.musicplayer4

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.appcompat.app.ActionBarDrawerToggle
import com.example.musicplayer4.databinding.ActivityAuditionHistoryBinding
import com.example.musicplayer4.databinding.ActivityMainBinding

class AuditionHistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAuditionHistoryBinding
    private lateinit var songAdapter: SongAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuditionHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)


    }
}