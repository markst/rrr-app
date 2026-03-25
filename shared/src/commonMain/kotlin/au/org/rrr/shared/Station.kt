package au.org.rrr.shared

data class Station(val id: String, val name: String, val streamUrl: String)

fun formatStationTitle(station: Station): String = "${station.name} (${station.id})"
