package com.example.vastplayer

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ima.ImaAdsLoader
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MediaSourceFactory
import androidx.media3.ui.PlayerView
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultDataSource
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {
    
    private lateinit var playerView: PlayerView
    private lateinit var player: ExoPlayer
    private lateinit var etAdTagUrl: TextInputEditText
    private lateinit var btnLoadAd: Button
    private var adsLoader: ImaAdsLoader? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        initializeViews()
        initializePlayer()
        setupClickListeners()
    }
    
    private fun initializeViews() {
        playerView = findViewById(R.id.playerView)
        etAdTagUrl = findViewById(R.id.etAdTagUrl)
        btnLoadAd = findViewById(R.id.btnLoadAd)
    }
    
    private fun initializePlayer() {
        adsLoader = ImaAdsLoader.Builder(this).build()
        
        val dataSourceFactory: DataSource.Factory = DefaultDataSource.Factory(this)
        val mediaSourceFactory: MediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
            .setAdsLoaderProvider { adsLoader }
            .setAdViewProvider(playerView)
        
        player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(mediaSourceFactory)
            .build()
        
        // IMPORTANT: Set player to adsLoader before preparing
        adsLoader?.setPlayer(player)
        
        // Add error listener
        player.addListener(object : androidx.media3.common.Player.Listener {
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                Log.e("MainActivity", "Player error: ${error.message}", error)
                Toast.makeText(this@MainActivity, "Playback error: ${error.message}", Toast.LENGTH_LONG).show()
            }
            
            override fun onPlaybackStateChanged(playbackState: Int) {
                Log.d("MainActivity", "Playback state changed to: $playbackState")
            }
        })
        
        playerView.player = player
    }
    
    private fun setupClickListeners() {
        btnLoadAd.setOnClickListener {
            val adTagUrl = etAdTagUrl.text.toString().trim()
            if (adTagUrl.isNotEmpty()) {
                loadVastAd(adTagUrl)
            } else {
                Toast.makeText(this, "Please enter a valid VAST ad tag URL", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun loadVastAd(adTagUrl: String) {
        try {
            Log.d("MainActivity", "Starting to load VAST ad from: $adTagUrl")
            
            // Create a sample content video URL (you can replace this with your own content)
            val contentVideoUrl = "https://storage.googleapis.com/gvabox/media/samples/stock.mp4"
            
            // Reset player first
            player.stop()
            player.clearMediaItems()
            
            // Create media item with ad tag
            val mediaItem = MediaItem.Builder()
                .setUri(contentVideoUrl)
                .setAdsConfiguration(
                    MediaItem.AdsConfiguration.Builder(android.net.Uri.parse(adTagUrl))
                        .build()
                )
                .build()
            
            Log.d("MainActivity", "Media item created, setting to player")
            
            // Set the media item and prepare the player
            player.setMediaItem(mediaItem)
            player.prepare()
            player.playWhenReady = true
            
            Log.d("MainActivity", "Player prepared and set to play")
            Toast.makeText(this, "Loading VAST ad...", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Log.e("MainActivity", "Error loading VAST ad", e)
            e.printStackTrace()
            Toast.makeText(this, "Error loading ad: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        adsLoader?.let { adsLoader ->
            adsLoader.setPlayer(null)
            adsLoader.release()
        }
        player.release()
    }
    
    override fun onPause() {
        super.onPause()
        player.pause()
    }
    
    override fun onResume() {
        super.onResume()
        if (player.playbackState != androidx.media3.common.Player.STATE_IDLE) {
            player.play()
        }
    }
}