package app.viewmodel

import app.player.RadioPlayer
import app.model.OnDemandItem
import app.repository.OndemandRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.hoc081098.kmp.viewmodel.ViewModel
import io.ktor.http.Url

class OndemandViewModel(
    private val repository: OndemandRepository,
    private val mediaPlayer: RadioPlayer
) : ViewModel() {
    // private val viewModelScope = CoroutineScope(Dispatchers.Main)
    // private val job = SupervisorJob()
    // private val viewModelScope = CoroutineScope(Dispatchers.Main + job)

    private val _items = MutableStateFlow<List<OnDemandItem>>(emptyList())

    val items: StateFlow<List<OnDemandItem>> = _items

    init {
        viewModelScope.launch {
            try {
                val response = repository.fetchOndemandItems()
                _items.value = response?.items ?: emptyList()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun tappedItem(item: OnDemandItem) {
        viewModelScope.launch {
            val clipUrl = repository.getClip(item)
            if (clipUrl != null) {
                // Update UI or state with the clip URL
                println("Clip URL: $clipUrl")
                mediaPlayer.playItem(clipUrl)
            } else {
                println("Failed to get clip URL")
            }
        }

    }

//    override fun onDestroy() {
//        viewModelScope.cancel()
//    }
}
