package com.tpo.task3

class Speaker(
    name: String,
    val energy: Int = 1,
) : Person(name) {
    init {
        require(energy in 1..10) { "energy должен быть в диапазоне 1..10, получено: $energy" }
    }
    var platform: Platform? = null
        private set

    var isAddressing: Boolean = false
        private set

    val isOnPlatform: Boolean get() = platform != null

    fun addressCrowd(crowd: Crowd) {
        check(isOnPlatform) { "Оратор не на помосте — не может обратиться к толпе" }
        isAddressing = true
        crowd.cheer { prev -> prev + energy }
    }

    fun stopAddressing() {
        isAddressing = false
    }

    internal fun setPlatform(platform: Platform?) {
        this.platform = platform
    }

    override fun toString(): String {
        return "Speaker(name='$name', onPlatform=$isOnPlatform, addressing=$isAddressing)"
    }
}
