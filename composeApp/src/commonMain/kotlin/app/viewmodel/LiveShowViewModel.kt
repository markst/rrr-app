package app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import app.player.RadioPlayer
import app.repository.OnAirRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * A state for the [LiveShowScreen] that holds the relevant properties.
 */
interface LiveShowState {
    /**
     * Represents the current status of the live show (e.g., loading, playing, paused, or error).
     */
    val status: LiveShowStatus

    /**
     * The title of the live show.
     */
    val title: String

    /**
     * The description or details about the live show.
     */
    val description: String

    /**
     * The end time of the live show. Used to determine when to refresh the show info.
     */
    val endTime: String?

    /**
     * Called when the play/pause button is clicked.
     * Toggling the playback status.
     */
    fun onPlayPauseClick()

    /**
     * Starts the playback
     */
    fun start()
}

/**
 * The possible states of a live show.
 */
enum class LiveShowStatus {
    Loading,
    Playing,
    Paused,
    Error
}

class LiveShowViewModel(
    state: LiveShowState
) : ViewModel(), LiveShowState by state

class LiveShowStateImpl(
    private val repository: OnAirRepository,
    private val coroutineScope: CoroutineScope,
    private val mediaPlayer: RadioPlayer
) : LiveShowState {
    override var status: LiveShowStatus by mutableStateOf(LiveShowStatus.Loading)
        private set
    override var title: String by mutableStateOf("Live Show Title")
        private set
    override var description: String by mutableStateOf( "Description of the current live show.")
        private set
    override val endTime: String? = null // Fetch or set dynamically when the show ends

    override fun onPlayPauseClick() {
        coroutineScope.launch {
            val url = repository.getLiveStreamUrl() ?: return@launch
            mediaPlayer.playItem(url)
            status = LiveShowStatus.Playing

            val showInfo = repository.getCurrentShowInfo()
            title = showInfo?.title ?: ""
            description = showInfo?.details ?: ""
        }
    }

    @OptIn(ExperimentalTime::class)
    override fun start() {
        coroutineScope.launch {
            val showInfo = repository.getCurrentShowInfo()
            showInfo?.endTime?.let {
                val endDate = nextOccurrenceOf(showInfo.endTime)
                print("Refresh after ${showInfo.endTime} - $endDate")
            }

            title = showInfo?.title ?: ""
            description = showInfo?.details ?: ""
        }
    }

    @OptIn(ExperimentalTime::class)
    fun nextOccurrenceOf(timeString: String, zone: TimeZone = TimeZone.currentSystemDefault()): Instant {
        val parts = timeString.split(":").map { it.toInt() }
        val hour = parts[0]
        val minute = parts[1]

        val now = kotlin.time.Clock.System.now().toLocalDateTime(zone)
        val todayAtTime = LocalDateTime(
            year = now.year,
            month = now.month.number,
            day = now.day,
            hour = hour,
            minute = minute,
            second = 0,
            nanosecond = 0
        )

        val todayAtInstant = todayAtTime.toInstant(zone)
        return if (todayAtInstant > kotlin.time.Clock.System.now()) {
            todayAtInstant
        } else {
            // add one day
            val tomorrow = now.date.plus(1, DateTimeUnit.DAY)
            LocalDateTime(
                year = tomorrow.year,
                month = tomorrow.month.number,
                day = tomorrow.day,
                hour = hour,
                minute = minute,
                second = 0,
                nanosecond = 0
            ).toInstant(zone)
        }
    }

}