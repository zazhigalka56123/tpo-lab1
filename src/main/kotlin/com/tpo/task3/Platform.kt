package com.tpo.task3

class Platform {
    var building: Building? = null
        private set

    var speaker: Speaker? = null
        private set

    val hasSpeaker: Boolean get() = speaker != null
    val isInFrontOfBuilding: Boolean get() = building != null

    fun placeInFrontOf(building: Building) {
        this.building = building
        building.setPlatform(this)
    }

    fun placeSpeaker(speaker: Speaker) {
        this.speaker = speaker
        speaker.setPlatform(this)
    }

    fun removeSpeaker() {
        speaker?.setPlatform(null)
        speaker = null
    }

    override fun toString(): String {
        return "Platform(building=${building?.name ?: "none"}, speaker=${speaker?.name ?: "none"})"
    }
}
