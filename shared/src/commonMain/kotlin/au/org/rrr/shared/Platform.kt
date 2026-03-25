package au.org.rrr.shared

expect class Platform() {
    val name: String
}

fun greeting(): String = "Running tests on ${Platform().name}"
