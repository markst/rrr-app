package app.player

// TODO: Label progress pair?
typealias Progress = Pair<Double, Double>

enum class PlaybackState {
    PLAYING, PAUSED, STOPPED, BUFFERING
}

interface MediaPlayerItem {
    val title: String
    val artist: String?
    val url: String // Use String to be platform-agnostic
    val isLive: Boolean
    val artworkUrl: String?
}

interface PlatformMediaPlayer {
    fun playItem(mediaPlayerItem: MediaPlayerItem)
    fun play()
    fun pause()
    fun stop()
    fun skip(seconds: Int)
    fun seekTo(seconds: Int)

    fun subscribeState(callback: (PlaybackState) -> Unit)
    fun subscribeProgress(callback: (Progress) -> Unit)
}