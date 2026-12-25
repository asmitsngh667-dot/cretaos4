package com.cretaos.domain

/** A vehicle value that always says where it came from. */
sealed interface Reading<out T> {
    data class Live<T>(val value: T) : Reading<T>
    data class Simulated<T>(val value: T) : Reading<T>
    data object Unavailable : Reading<Nothing>
}

fun <T> Reading<T>.label(): String = when (this) {
    is Reading.Live -> "$value"
    is Reading.Simulated -> "$value (simulated)"
    Reading.Unavailable -> "Unavailable"
}
