package com.tpo.task3

class Building(
    val name: String,
    val floors: Int,
) {
    init {
        require(name.isNotBlank()) { "Название здания не может быть пустым" }
        require(floors >= 1) { "Количество этажей должно быть >= 1" }
    }

    private val _windows = mutableListOf<Window>()
    val windows: List<Window> get() = _windows.toList()

    var platform: Platform? = null
        private set

    val hasPlatform: Boolean get() = platform != null

    fun addWindow(
        floor: Int,
        isMajestic: Boolean,
    ): Window {
        require(floor in 1..floors) { "Этаж $floor вне допустимого диапазона 1..$floors" }

        val window = Window(floor, isMajestic)
        _windows.add(window)

        return window
    }

    fun getWindowsOnFloor(floor: Int): List<Window> {
        return _windows.filter { it.floor == floor }
    }

    fun windowDensity(): Double = windows.size.toDouble() / floors

    fun majesticRatio(): Double {
        if (windows.isEmpty()) return 0.0
        return getMajesticWindows().size.toDouble() / windows.size
    }

    fun getMajesticWindows(): List<Window> {
        return _windows.filter { it.isMajestic }
    }

    internal fun setPlatform(platform: Platform?) {
        this.platform = platform
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other?.javaClass != javaClass) return false
        other as Building
        return name == other.name && floors == other.floors
    }

    override fun hashCode(): Int {
        return 31 * name.hashCode() + floors
    }

    override fun toString(): String {
        return "Building(name='$name', floors=$floors, windows=${_windows.size})"
    }
}
