package com.example.musicplayer4

sealed class ListItem {
    data class Header(val letter: Char) : ListItem()
    data class Song(val music: Music) : ListItem()
    companion object {
        const val TYPE_HEADER = 0
        const val TYPE_ITEM = 1
    }
}