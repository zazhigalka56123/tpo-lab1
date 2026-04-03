package com.tpo.task3

class Scene {
    val arthur = Person("Артур")
    val crowd = Crowd()
    val building = Building("Здание", 2)
    val platform = Platform()
    val speaker = Speaker("Оратор")

    init {
        building.addWindow(2, true)
        platform.placeInFrontOf(building)
        platform.placeSpeaker(speaker)
    }

    fun play() {
        val window = building.getMajesticWindows().first { it.floor == 2 }
        speaker.addressCrowd(crowd)
        arthur.discover("скольжение по воздуху")
        arthur.slideToWindow(window)
    }
}
