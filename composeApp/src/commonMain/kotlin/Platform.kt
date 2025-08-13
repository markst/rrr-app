interface Platform {
    val name: String
    val iOS: Boolean
}

expect fun getPlatform(): Platform