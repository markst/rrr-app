package app.navigation

import app.model.OnDemandItem
import kotlinx.serialization.Serializable

@Serializable
object OnDemandList

@Serializable
data class DetailDestination(
    val itemId: Int
)

fun OnDemandItem.toDetailDestination(): DetailDestination {
    return DetailDestination(
        itemId = this.id ?: 0
    )
}