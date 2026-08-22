package com.c2c.util

import android.content.Context
import android.media.MediaPlayer

class AndroidAudioPlayer(private val context: Context) : AudioPlayer {
    private var mediaPlayer: MediaPlayer? = null

    override fun playAsset(path: String) {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            
            val descriptor = context.assets.openFd(path)
            mediaPlayer = MediaPlayer().apply {
                setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
                descriptor.close()
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}