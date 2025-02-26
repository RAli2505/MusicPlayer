package com.example.musicplayer4

sealed class ListItem {
    data class Header(val letter: String) : ListItem()
    data class Song(val music: Music) : ListItem()

}