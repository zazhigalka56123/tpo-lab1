package com.tpo.task3

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.math.exp

@DisplayName("Доменная модель: сцена из текста")
class DomainModelTest {
    @Nested
    @DisplayName("Window")
    inner class WindowTest {
        @Test
        @DisplayName("Создание корректного окна")
        fun testCreation() {
            val window = Window(2, true)
            assertEquals(2, window.floor)
            assertTrue(window.isMajestic)
        }

        @Test
        @DisplayName("Создание обычного окна")
        fun testNonMajestic() {
            val window = Window(1, false)
            assertFalse(window.isMajestic)
        }

        @Test
        @DisplayName("Этаж 0 — исключение")
        fun testFloorZero() {
            assertThrows<IllegalArgumentException> { Window(0, true) }
        }

        @Test
        @DisplayName("Отрицательный этаж — исключение")
        fun testNegativeFloor() {
            assertThrows<IllegalArgumentException> { Window(-1, false) }
        }

        @Test
        @DisplayName("Равенство по значению (data class)")
        fun testEquality() {
            assertEquals(Window(2, true), Window(2, true))
            assertNotEquals(Window(2, true), Window(3, true))
            assertNotEquals(Window(2, true), Window(2, false))
        }

        @Test
        @DisplayName("heightFromGround: floor=1 -> 1.5 м при floorHeight=3.0")
        fun testHeightFloor1() {
            assertEquals(1.5, Window(1, false).heightFromGround(), 1e-9)
        }

        @Test
        @DisplayName("heightFromGround: floor=2 -> 4.5 м при floorHeight=3.0")
        fun testHeightFloor2() {
            assertEquals(4.5, Window(2, true).heightFromGround(), 1e-9)
        }

        @Test
        @DisplayName("heightFromGround: кастомный floorHeight=4.0, floor=2 -> 6.0 м")
        fun testHeightCustomFloorHeight() {
            assertEquals(6.0, Window(2, true).heightFromGround(4.0), 1e-9)
        }

        @Test
        @DisplayName("heightFromGround: floorHeight ≤ 0 — исключение")
        fun testHeightInvalidFloorHeight() {
            assertThrows<IllegalArgumentException> { Window(1, false).heightFromGround(0.0) }
            assertThrows<IllegalArgumentException> { Window(1, false).heightFromGround(-1.0) }
        }
    }

    @Nested
    @DisplayName("Building")
    inner class BuildingTest {
        @Test
        @DisplayName("Создание корректного здания")
        fun testCreation() {
            val building = Building("Ратуша", 3)
            assertEquals("Ратуша", building.name)
            assertEquals(3, building.floors)
            assertTrue(building.windows.isEmpty())
            assertFalse(building.hasPlatform)
        }

        @Test
        @DisplayName("Пустое название — исключение")
        fun testBlankName() {
            assertThrows<IllegalArgumentException> { Building("", 2) }
            assertThrows<IllegalArgumentException> { Building("   ", 2) }
        }

        @Test
        @DisplayName("Нулевые этажи — исключение")
        fun testZeroFloors() {
            assertThrows<IllegalArgumentException> { Building("Здание", 0) }
        }

        @Test
        @DisplayName("Отрицательные этажи — исключение")
        fun testNegativeFloors() {
            assertThrows<IllegalArgumentException> { Building("Здание", -1) }
        }

        @Test
        @DisplayName("Добавление окна")
        fun testAddWindow() {
            val building = Building("Здание", 3)
            val window = building.addWindow(2, true)

            assertEquals(2, window.floor)
            assertTrue(window.isMajestic)
            assertEquals(1, building.windows.size)
        }

        @Test
        @DisplayName("Окно на несуществующем этаже — исключение")
        fun testAddWindowInvalidFloor() {
            val building = Building("Здание", 2)
            assertThrows<IllegalArgumentException> { building.addWindow(3, false) }
        }

        @Test
        @DisplayName("Окно на нулевом этаже — исключение")
        fun testAddWindowZeroFloor() {
            val building = Building("Здание", 2)
            assertThrows<IllegalArgumentException> { building.addWindow(0, false) }
        }

        @Test
        @DisplayName("Получение окон на этаже")
        fun testGetWindowsOnFloor() {
            val building = Building("Здание", 3)
            building.addWindow(1, false)
            building.addWindow(2, true)
            building.addWindow(2, false)
            building.addWindow(3, true)

            assertEquals(2, building.getWindowsOnFloor(2).size)
            assertEquals(1, building.getWindowsOnFloor(1).size)
            assertEquals(0, building.getWindowsOnFloor(0).size)
        }

        @Test
        @DisplayName("Получение величественных окон")
        fun testGetMajesticWindows() {
            val building = Building("Здание", 3)
            building.addWindow(1, false)
            building.addWindow(2, true)
            building.addWindow(3, true)

            val majestic = building.getMajesticWindows()
            assertEquals(2, majestic.size)
            assertTrue(majestic.all { it.isMajestic })
        }

        @Test
        @DisplayName("windows — defensive copy")
        fun testWindowsDefensiveCopy() {
            val building = Building("Здание", 2)
            building.addWindow(1, false)
            val snapshot = building.windows
            building.addWindow(2, true)

            assertEquals(1, snapshot.size)
            assertEquals(2, building.windows.size)
        }

        @Test
        @DisplayName("Равенство по имени и этажам")
        fun testEquality() {
            assertEquals(Building("А", 2), Building("А", 2))
            assertNotEquals(Building("А", 2), Building("Б", 2))
            assertNotEquals(Building("А", 2), Building("А", 3))
        }

        @Test
        @DisplayName("windowDensity: 0 окон -> 0.0")
        fun testWindowDensityEmpty() {
            assertEquals(0.0, Building("Здание", 2).windowDensity(), 1e-9)
        }

        @Test
        @DisplayName("windowDensity: 4 окна / 2 этажа -> 2.0")
        fun testWindowDensity() {
            val b = Building("Здание", 2)
            repeat(4) { b.addWindow(1, false) }
            assertEquals(2.0, b.windowDensity(), 1e-9)
        }

        @Test
        @DisplayName("windowDensity: 3 окна / 3 этажа -> 1.0")
        fun testWindowDensityOne() {
            val b = Building("Здание", 3)
            b.addWindow(1, false); b.addWindow(2, true); b.addWindow(3, false)
            assertEquals(1.0, b.windowDensity(), 1e-9)
        }

        @Test
        @DisplayName("majesticRatio: пустой список -> 0.0")
        fun testMajesticRatioEmpty() {
            assertEquals(0.0, Building("Здание", 2).majesticRatio(), 1e-9)
        }

        @Test
        @DisplayName("majesticRatio: 2 majestic из 4 -> 0.5")
        fun testMajesticRatioHalf() {
            val b = Building("Здание", 2)
            b.addWindow(1, false); b.addWindow(1, false)
            b.addWindow(2, true); b.addWindow(2, true)
            assertEquals(0.5, b.majesticRatio(), 1e-9)
        }

        @Test
        @DisplayName("majesticRatio: все majestic -> 1.0")
        fun testMajesticRatioAll() {
            val b = Building("Здание", 2)
            b.addWindow(1, true); b.addWindow(2, true)
            assertEquals(1.0, b.majesticRatio(), 1e-9)
        }
    }

    @Nested
    @DisplayName("Crowd")
    inner class CrowdTest {
        @Test
        @DisplayName("Начальное состояние — спокойная")
        fun testInitialState() {
            val crowd = Crowd()
            assertEquals(Crowd.Mood.CALM, crowd.mood)
            assertFalse(crowd.isCheering)
            assertEquals(0, crowd.cheerCount)
        }

        @Test
        @DisplayName("cheer — толпа ликует, счётчик растёт")
        fun testCheer() {
            val crowd = Crowd()
            crowd.cheer()

            assertEquals(Crowd.Mood.CHEERING, crowd.mood)
            assertTrue(crowd.isCheering)
            assertEquals(1, crowd.cheerCount)
        }

        @Test
        @DisplayName("Повторные cheer — счётчик накапливается")
        fun testMultipleCheers() {
            val crowd = Crowd()
            crowd.cheer()
            crowd.cheer()
            crowd.cheer()

            assertEquals(3, crowd.cheerCount)
            assertTrue(crowd.isCheering)
        }

        @Test
        @DisplayName("excite — толпа взволнована, но не кричит")
        fun testExcite() {
            val crowd = Crowd()
            crowd.excite()

            assertEquals(Crowd.Mood.EXCITED, crowd.mood)
            assertFalse(crowd.isCheering)
        }

        @Test
        @DisplayName("calmDown — толпа успокаивается")
        fun testCalmDown() {
            val crowd = Crowd()
            crowd.cheer()
            crowd.calmDown()

            assertEquals(Crowd.Mood.CALM, crowd.mood)
            assertFalse(crowd.isCheering)
        }

        @Test
        @DisplayName("cheer с лямбдой: удвоение — cheer { it * 2 }")
        fun testCheerLambdaDouble() {
            val crowd = Crowd()
            crowd.cheer { it + 3 }    // 0 + 3 = 3
            crowd.cheer { it * 2 }    // 3 * 2 = 6
            assertEquals(6, crowd.cheerCount)
        }

        @Test
        @DisplayName("cheer с лямбдой: большой прыжок — cheer { it + 5 }")
        fun testCheerLambdaBurst() {
            val crowd = Crowd()
            crowd.cheer { it + 5 }
            assertEquals(5, crowd.cheerCount)
        }

        @Test
        @DisplayName("excitementLevel: 0 криков -> 0.0")
        fun testExcitementZero() {
            assertEquals(0.0, Crowd().excitementLevel(), 1e-9)
        }

        @Test
        @DisplayName("excitementLevel: 1 крик -> 1 - exp(-0.5)")
        fun testExcitementOne() {
            val crowd = Crowd()
            crowd.cheer()
            assertEquals(1.0 - exp(-0.5), crowd.excitementLevel(), 1e-9)
        }

        @Test
        @DisplayName("excitementLevel: 2 крика -> 1 - exp(-1.0)")
        fun testExcitementTwo() {
            val crowd = Crowd()
            crowd.cheer(); crowd.cheer()
            assertEquals(1.0 - exp(-1.0), crowd.excitementLevel(), 1e-9)
        }

        @Test
        @DisplayName("excitementLevel: растёт монотонно с cheerCount")
        fun testExcitementMonotone() {
            val crowd = Crowd()
            var prev = crowd.excitementLevel()
            repeat(5) {
                crowd.cheer()
                val cur = crowd.excitementLevel()
                assertTrue(cur > prev)
                prev = cur
            }
        }

        @Test
        @DisplayName("excitementLevel: после calmDown cheerCount не сбрасывается -> level остаётся")
        fun testExcitementAfterCalmDown() {
            val crowd = Crowd()
            crowd.cheer(); crowd.cheer()
            val levelBefore = crowd.excitementLevel()
            crowd.calmDown()
            assertEquals(levelBefore, crowd.excitementLevel(), 1e-9)
        }

        @Test
        @DisplayName("Переходы состояний: CALM -> CHEERING -> CALM -> EXCITED -> CHEERING")
        fun testMoodTransitions() {
            val crowd = Crowd()

            crowd.cheer()
            assertEquals(Crowd.Mood.CHEERING, crowd.mood)

            crowd.calmDown()
            assertEquals(Crowd.Mood.CALM, crowd.mood)

            crowd.excite()
            assertEquals(Crowd.Mood.EXCITED, crowd.mood)

            crowd.cheer()
            assertEquals(Crowd.Mood.CHEERING, crowd.mood)
        }
    }

    @Nested
    @DisplayName("Person")
    inner class PersonTest {
        @Test
        @DisplayName("Создание персонажа")
        fun testCreation() {
            val person = Person("Артур")
            assertEquals("Артур", person.name)
            assertFalse(person.isSliding)
            assertNull(person.targetWindow)
            assertNull(person.lastDiscovery)
        }

        @Test
        @DisplayName("Пустое имя — исключение")
        fun testBlankName() {
            assertThrows<IllegalArgumentException> { Person("") }
            assertThrows<IllegalArgumentException> { Person("   ") }
        }

        @Test
        @DisplayName("slideToWindow — персонаж начинает скользить")
        fun testSlideToWindow() {
            val person = Person("Артур")
            val window = Window(2, true)

            person.slideToWindow(window)

            assertTrue(person.isSliding)
            assertEquals(window, person.targetWindow)
        }

        @Test
        @DisplayName("stopSliding — персонаж останавливается")
        fun testStopSliding() {
            val person = Person("Артур")
            person.slideToWindow(Window(2, true))
            person.stopSliding()

            assertFalse(person.isSliding)
            assertNull(person.targetWindow)
        }

        @Test
        @DisplayName("discover — сохраняет наблюдение в lastDiscovery")
        fun testDiscover() {
            val person = Person("Артур")
            person.discover("скольжение по воздуху")

            assertEquals("скольжение по воздуху", person.lastDiscovery)
        }

        @Test
        @DisplayName("discover — повторный вызов перезаписывает")
        fun testDiscoverOverwrite() {
            val person = Person("Артур")
            person.discover("первое")
            person.discover("второе")

            assertEquals("второе", person.lastDiscovery)
        }

        @Test
        @DisplayName("discover с пустой строкой — исключение")
        fun testDiscoverBlank() {
            val person = Person("Артур")
            assertThrows<IllegalArgumentException> { person.discover("") }
            assertThrows<IllegalArgumentException> { person.discover("   ") }
        }

        @Test
        @DisplayName("equals по javaClass + name: Person ≠ Speaker с одним именем")
        fun testEqualsWithSubclass() {
            val person = Person("Артур")
            val speaker = Speaker("Артур")

            assertNotEquals(person, speaker)
            assertNotEquals(speaker, person)
        }

        @Test
        @DisplayName("airDistanceToTarget: не скользит -> null")
        fun testAirDistanceNotSliding() {
            assertNull(Person("Артур").airDistanceToTarget())
        }

        @Test
        @DisplayName("airDistanceToTarget: Window(2,true) -> 4.5 м")
        fun testAirDistanceFloor2() {
            val person = Person("Артур")
            person.slideToWindow(Window(2, true))
            assertEquals(4.5, person.airDistanceToTarget()!!, 1e-9)
        }

        @Test
        @DisplayName("airDistanceToTarget: кастомный floorHeight=4.0, Window(1,true) -> 2.0 м")
        fun testAirDistanceCustomFloorHeight() {
            val person = Person("Артур")
            person.slideToWindow(Window(1, true))
            assertEquals(2.0, person.airDistanceToTarget(4.0)!!, 1e-9)
        }

        @Test
        @DisplayName("airDistanceToTarget: после stopSliding -> null")
        fun testAirDistanceAfterStop() {
            val person = Person("Артур")
            person.slideToWindow(Window(2, true))
            person.stopSliding()
            assertNull(person.airDistanceToTarget())
        }

        @Test
        @DisplayName("equals: два Person с одним именем равны")
        fun testEquals() {
            val p1 = Person("Артур")
            val p2 = Person("Артур")
            val p3 = Person("Форд")

            assertEquals(p1, p2)
            assertNotEquals(p1, p3)
            assertEquals(p1.hashCode(), p2.hashCode())
        }
    }

    @Nested
    @DisplayName("Speaker")
    inner class SpeakerTest {
        @Test
        @DisplayName("Начальное состояние — не на помосте, не обращается")
        fun testInitialState() {
            val speaker = Speaker("Оратор")
            assertFalse(speaker.isOnPlatform)
            assertFalse(speaker.isAddressing)
            assertNull(speaker.platform)
        }

        @Test
        @DisplayName("addressCrowd — оратор обращается и толпа ликует")
        fun testAddressCrowd() {
            val platform = Platform()
            val speaker = Speaker("Оратор")
            platform.placeSpeaker(speaker)
            val crowd = Crowd()

            speaker.addressCrowd(crowd)

            assertTrue(speaker.isAddressing)
            assertEquals(Crowd.Mood.CHEERING, crowd.mood)
            assertEquals(1, crowd.cheerCount)
        }

        @Test
        @DisplayName("addressCrowd без помоста — исключение")
        fun testAddressCrowdWithoutPlatform() {
            val speaker = Speaker("Оратор")
            val crowd = Crowd()

            assertThrows<IllegalStateException> { speaker.addressCrowd(crowd) }
        }

        @Test
        @DisplayName("stopAddressing — оратор прекращает обращение")
        fun testStopAddressing() {
            val platform = Platform()
            val speaker = Speaker("Оратор")
            platform.placeSpeaker(speaker)
            val crowd = Crowd()

            speaker.addressCrowd(crowd)
            speaker.stopAddressing()

            assertFalse(speaker.isAddressing)
        }

        @Test
        @DisplayName("Многократное addressCrowd — cheerCount накапливается")
        fun testMultipleAddresses() {
            val platform = Platform()
            val speaker = Speaker("Оратор")
            platform.placeSpeaker(speaker)
            val crowd = Crowd()

            speaker.addressCrowd(crowd)
            speaker.addressCrowd(crowd)

            assertEquals(2, crowd.cheerCount)
        }

        @Test
        @DisplayName("energy=1 (дефолт): один addressCrowd -> cheerCount==1")
        fun testEnergyDefault() {
            val platform = Platform()
            val speaker = Speaker("Оратор")
            platform.placeSpeaker(speaker)
            val crowd = Crowd()

            speaker.addressCrowd(crowd)
            assertEquals(1, crowd.cheerCount)
        }

        @Test
        @DisplayName("energy=3: один addressCrowd -> cheerCount==3")
        fun testEnergyThree() {
            val platform = Platform()
            val speaker = Speaker("Оратор", energy = 3)
            platform.placeSpeaker(speaker)
            val crowd = Crowd()

            speaker.addressCrowd(crowd)
            assertEquals(3, crowd.cheerCount)
        }

        @Test
        @DisplayName("energy=3: два addressCrowd -> cheerCount==6")
        fun testEnergyThreeTwice() {
            val platform = Platform()
            val speaker = Speaker("Оратор", energy = 3)
            platform.placeSpeaker(speaker)
            val crowd = Crowd()

            speaker.addressCrowd(crowd)
            speaker.addressCrowd(crowd)
            assertEquals(6, crowd.cheerCount)
        }

        @Test
        @DisplayName("energy=0 — исключение")
        fun testEnergyZero() {
            assertThrows<IllegalArgumentException> { Speaker("Оратор", energy = 0) }
        }

        @Test
        @DisplayName("energy=11 — исключение")
        fun testEnergyTooHigh() {
            assertThrows<IllegalArgumentException> { Speaker("Оратор", energy = 11) }
        }

        @Test
        @DisplayName("Speaker наследует Person — имеет isSliding и discover")
        fun testInheritance() {
            val speaker = Speaker("Цицерон")
            assertEquals("Цицерон", speaker.name)
            assertFalse(speaker.isSliding)
            assertNull(speaker.lastDiscovery)
        }
    }

    @Nested
    @DisplayName("Platform")
    inner class PlatformTest {
        @Test
        @DisplayName("Новый помост — пустой")
        fun testInitialState() {
            val platform = Platform()
            assertNull(platform.building)
            assertNull(platform.speaker)
            assertFalse(platform.hasSpeaker)
            assertFalse(platform.isInFrontOfBuilding)
        }

        @Test
        @DisplayName("placeInFrontOf — двусторонняя связь с зданием")
        fun testPlaceInFrontOf() {
            val building = Building("Здание", 2)
            val platform = Platform()

            platform.placeInFrontOf(building)

            assertTrue(platform.isInFrontOfBuilding)
            assertEquals(building, platform.building)
            assertTrue(building.hasPlatform)
            assertEquals(platform, building.platform)
        }

        @Test
        @DisplayName("placeSpeaker — двусторонняя связь с оратором")
        fun testPlaceSpeaker() {
            val platform = Platform()
            val speaker = Speaker("Оратор")

            platform.placeSpeaker(speaker)

            assertTrue(platform.hasSpeaker)
            assertEquals(speaker, platform.speaker)
            assertTrue(speaker.isOnPlatform)
            assertEquals(platform, speaker.platform)
        }

        @Test
        @DisplayName("removeSpeaker — оратор уходит с помоста")
        fun testRemoveSpeaker() {
            val platform = Platform()
            val speaker = Speaker("Оратор")
            platform.placeSpeaker(speaker)

            platform.removeSpeaker()

            assertFalse(platform.hasSpeaker)
            assertNull(platform.speaker)
            assertFalse(speaker.isOnPlatform)
            assertNull(speaker.platform)
        }
    }

    @Nested
    @DisplayName("Scene — интеграционный тест")
    inner class SceneTest {
        @Test
        @DisplayName("Структура сцены после init")
        fun testSceneStructure() {
            val scene = Scene()

            assertTrue(scene.building.hasPlatform)
            assertEquals(scene.platform, scene.building.platform)
            assertTrue(scene.platform.isInFrontOfBuilding)
            assertTrue(scene.platform.hasSpeaker)
            assertTrue(scene.speaker.isOnPlatform)
            assertFalse(scene.building.getMajesticWindows().isEmpty())
        }

        @Test
        @DisplayName("play — полная сцена из текста")
        fun testPlay() {
            val scene = Scene()
            scene.play()

            assertTrue(scene.crowd.isCheering)
            assertTrue(scene.crowd.cheerCount >= 1)

            assertTrue(scene.speaker.isAddressing)

            assertEquals("скольжение по воздуху", scene.arthur.lastDiscovery)
            assertTrue(scene.arthur.isSliding)
            assertNotNull(scene.arthur.targetWindow)
            assertTrue(scene.arthur.targetWindow!!.isMajestic)
            assertEquals(2, scene.arthur.targetWindow!!.floor)
        }

        @Test
        @DisplayName("play — оратор обращается к толпе раньше чем Артур скользит")
        fun testPlayOrder() {
            val scene = Scene()

            assertFalse(scene.crowd.isCheering)
            assertFalse(scene.arthur.isSliding)

            scene.play()

            assertTrue(scene.crowd.isCheering)
            assertTrue(scene.arthur.isSliding)
        }

        @Test
        @DisplayName("Здание — 2 этажа, величественное окно на 2 этаже")
        fun testBuildingStructure() {
            val scene = Scene()
            val building = scene.building

            assertEquals(2, building.floors)
            val majestic = building.getMajesticWindows()
            assertTrue(majestic.isNotEmpty())
            assertTrue(majestic.all { it.floor == 2 })
        }
    }
}
