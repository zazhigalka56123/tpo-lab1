package com.tpo.task3

import kotlin.math.exp

class Crowd {
    enum class Mood {
        CALM,
        EXCITED,
        CHEERING
    }

    var mood: Mood = Mood.CALM
        private set

    var cheerCount: Int = 0
        private set

    val isCheering: Boolean get() = mood == Mood.CHEERING

    fun cheer(lambda: (Int) -> Int = { it + 1 }) {
        mood = Mood.CHEERING
        cheerCount = lambda(cheerCount)
    }

    fun excite() {
        mood = Mood.EXCITED
    }

    fun excitementLevel(): Double = 1.0 - exp(-cheerCount * 0.5)

    fun calmDown() {
        mood = Mood.CALM
    }

    override fun toString(): String {
        return "Crowd(mood=$mood, cheerCount=$cheerCount)"
    }
}
