package com.tpo.task3

open class Person(
    val name: String,
) {
    init {
        require(name.isNotBlank()) { "Имя не может быть пустым" }
    }

    var isSliding: Boolean = false
        private set

    var targetWindow: Window? = null
        private set

    var lastDiscovery: String? = null
        private set

    fun slideToWindow(window: Window) {
        isSliding = true
        targetWindow = window
    }

    fun airDistanceToTarget(floorHeight: Double = 3.0): Double? =
        targetWindow?.heightFromGround(floorHeight)

    fun stopSliding() {
        isSliding = false
        targetWindow = null
    }

    fun discover(observation: String) {
        require(observation.isNotBlank()) { "Наблюдение не может быть пустым" }
        lastDiscovery = observation
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other?.javaClass != javaClass) return false
        other as Person
        return name == other.name
    }

    override fun hashCode(): Int {
        return 31 * javaClass.hashCode() + name.hashCode()
    }

    override fun toString(): String {
        return "Person(name='$name', sliding=$isSliding)"
    }
}
