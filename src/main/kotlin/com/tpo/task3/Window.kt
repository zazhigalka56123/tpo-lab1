package com.tpo.task3

data class Window(
    val floor: Int,
    val isMajestic: Boolean,
) {
    init {
        require(floor >= 1) { "Этаж должен быть >= 1, получено: $floor" }
    }

    fun heightFromGround(floorHeight: Double = 3.0): Double {
        require(floorHeight > 0) { "floorHeight должен быть > 0, получено: $floorHeight" }
        return (floor - 1) * floorHeight + floorHeight / 2.0
    }

    override fun toString(): String {
        return "Window(floor=$floor, majestic=$isMajestic)"
    }
}
