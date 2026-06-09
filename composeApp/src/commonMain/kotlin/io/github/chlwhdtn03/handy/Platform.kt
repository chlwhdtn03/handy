package io.github.chlwhdtn03.handy

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
