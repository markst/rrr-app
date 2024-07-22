package au.org.rrr.Player

import android.content.Context
import android.os.Handler
import android.os.Looper
import app.player.PlatformMediaPlayer
import app.player.PlaybackState
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import app.player.MediaPlayerItem
import app.player.Progress
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow

private const val POLL_INTERVAL_MS = 1000L // 1 second

class PlatformMediaPlayerImpl(context: Context) : PlatformMediaPlayer {

    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build()
    private val _state = MutableStateFlow(PlaybackState.STOPPED)
//    override val state: PlaybackState get() = _state.value

//    private val _progress = MutableStateFlow<Progress>(0 to 0)
    private val coroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val handler = Handler(Looper.getMainLooper())
    private val updateProgressRunnable = object : Runnable {
        override fun run() {
            val currentPosition = exoPlayer.currentPosition
            val duration = exoPlayer.duration
            // _progress.value = (0,0) //(currentPosition / 1000).toInt() to (duration / 1000).toInt()
            if (exoPlayer.isPlaying) {
                handler.postDelayed(this, POLL_INTERVAL_MS)
            }
        }
    }

    init {
        exoPlayer.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_IDLE -> _state.value = PlaybackState.STOPPED
                    Player.STATE_BUFFERING -> _state.value = PlaybackState.BUFFERING
                    Player.STATE_READY -> _state.value = if (exoPlayer.isPlaying) PlaybackState.PLAYING else PlaybackState.PAUSED
                    Player.STATE_ENDED -> _state.value = PlaybackState.STOPPED
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    handler.post(updateProgressRunnable)
                } else {
                    handler.removeCallbacks(updateProgressRunnable)
                }
            }
        })
    }

//    override val duration: Int?
//        get() = if (exoPlayer.duration > 0) (exoPlayer.duration / 1000).toInt() else null
//
//    override val progress: Int?
//        get() = if (exoPlayer.currentPosition > 0) (exoPlayer.currentPosition / 1000).toInt() else null

    override fun play() {
        exoPlayer.playWhenReady = true
        _state.value = PlaybackState.PLAYING
    }

    override fun pause() {
        exoPlayer.playWhenReady = false
        _state.value = PlaybackState.PAUSED
    }

    override fun stop() {
        exoPlayer.stop()
        _state.value = PlaybackState.STOPPED
        handler.removeCallbacks(updateProgressRunnable)
    }

    override fun skip(seconds: Int) {
        exoPlayer.seekTo(exoPlayer.currentPosition + seconds * 1000)
    }

    override fun seekTo(seconds: Int) {
        exoPlayer.seekTo((seconds * 1000).toLong())
    }

    override fun playItem(mediaPlayerItem: MediaPlayerItem) {
        val mediaItem = MediaItem.Builder()
            .setUri(mediaPlayerItem.url)
            .build()
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        play()
    }

    override fun subscribeState(callback: (PlaybackState) -> Unit) {
        coroutineScope.launch {
            _state.collect { playbackState ->
                callback(playbackState)
            }
        }
    }

    override fun subscribeProgress(callback: (Progress) -> Unit) {
        coroutineScope.launch {
//            _progress.collect { progress ->
//                callback(progress)
//            }
        }
    }
}
