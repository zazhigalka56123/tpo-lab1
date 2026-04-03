package com.tpo.task1

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import kotlin.math.PI
import kotlin.math.atan

@DisplayName("Модульные тесты разложения arctan(x) в степенной ряд")
class ArctanTest {

    companion object {
        private const val EPS = 1e-6
    }

    @Nested
    @DisplayName("Граничные значения области определения [-1, 1]")
    inner class BoundaryTests {
        @Test
        @DisplayName("arctan(0) = 0 — центральная точка ряда")
        fun testZero() {
            Assertions.assertEquals(0.0, arctanByTaylorSeries(0.0), EPS)
        }

        @Test
        @DisplayName("arctan(1) = π/4 — правая граница")
        fun testOne() {
            Assertions.assertEquals(PI / 4, arctanByTaylorSeries(1.0, 1e-6), 1e-3)
        }

        @Test
        @DisplayName("arctan(-1) = -π/4 — левая граница")
        fun testMinusOne() {
            Assertions.assertEquals(-PI / 4, arctanByTaylorSeries(-1.0, 1e-6), 1e-3)
        }
    }

    @Nested
    @DisplayName("Сравнение со стандартной Math.atan для различных x ∈ (-1, 1)")
    inner class ComparisonWithMathAtan {
        @ParameterizedTest(name = "arctan({0}) сравнение с Math.atan")
        @CsvSource(
            "0.0", "0.1", "0.25", "0.5", "0.75", "0.9", "0.99",
            "-0.1", "-0.25", "-0.5", "-0.75", "-0.9", "-0.99"
        )
        fun testAgainstMathAtan(x: Double) {
            val expected = atan(x)
            val actual = arctanByTaylorSeries(x)
            Assertions.assertEquals(
                expected, actual, EPS,
                "Для x=%.4f: ожидалось %.10f, получено %.10f".format(x, expected, actual)
            )
        }
    }

    @Nested
    @DisplayName("Математические свойства arctan(x)")
    inner class MathProperties {
        @Test
        @DisplayName("Нечётность: arctan(-x) = -arctan(x)")
        fun testOddFunction() {
            val values = doubleArrayOf(0.1, 0.3, 0.5, 0.7, 0.9, 1.0)
            for (x in values) {
                val pos = arctanByTaylorSeries(x)
                val neg = arctanByTaylorSeries(-x)
                Assertions.assertEquals(
                    -pos, neg, EPS,
                    "Нарушено свойство нечётности для x=%.2f".format(x)
                )
            }
        }

        @Test
        @DisplayName("Монотонность: arctan(x1) < arctan(x2) при x1 < x2")
        fun testMonotonicity() {
            var prev = arctanByTaylorSeries(-1.0)
            val points = doubleArrayOf(-0.75, -0.5, -0.25, 0.0, 0.25, 0.5, 0.75, 1.0)
            for (x in points) {
                val curr = arctanByTaylorSeries(x)
                Assertions.assertTrue(
                    prev < curr,
                    "Нарушена монотонность: arctan(prev) >= arctan(%.2f)".format(x)
                )
                prev = curr
            }
        }

        @Test
        @DisplayName("arctan(x) ∈ [-π/4, π/4] при x ∈ [-1, 1]")
        fun testRange() {
            val points = doubleArrayOf(-1.0, -0.5, 0.0, 0.5, 1.0)
            for (x in points) {
                val v = arctanByTaylorSeries(x)
                Assertions.assertTrue(
                    v >= -PI / 4 - EPS && v <= PI / 4 + EPS,
                    "arctan(%.2f) = %.10f вне диапазона [-π/4, π/4]".format(x, v)
                )
            }
        }
    }

    @Nested
    @DisplayName("Тесты точности при разных epsilon")
    inner class PrecisionTests {
        @Test
        @DisplayName("Грубая точность (epsilon = 0.1)")
        fun testCoarsePrecision() {
            val result = arctanByTaylorSeries(0.5, 0.1)
            Assertions.assertEquals(atan(0.5), result, 0.1)
        }

        @Test
        @DisplayName("Средняя точность (epsilon = 1e-4)")
        fun testMediumPrecision() {
            val result = arctanByTaylorSeries(0.5, 1e-4)
            Assertions.assertEquals(atan(0.5), result, 1e-3)
        }

        @Test
        @DisplayName("Высокая точность (epsilon = 1e-10)")
        fun testHighPrecision() {
            val result = arctanByTaylorSeries(0.5, 1e-10)
            Assertions.assertEquals(atan(0.5), result, 1e-9)
        }
    }

    @Nested
    @DisplayName("Малые значения x (близкие к 0)")
    inner class SmallValues {
        @Test
        @DisplayName("При x→0: arctan(x) ≈ x")
        fun testVerySmallX() {
            val x = 1e-8
            Assertions.assertEquals(
                x, arctanByTaylorSeries(x), 1e-15,
                "Для очень малых x arctan(x) должен быть приблизительно равен x"
            )
        }

        @Test
        @DisplayName("arctan(0.001)")
        fun testSmallPositive() {
            Assertions.assertEquals(atan(0.001), arctanByTaylorSeries(0.001), EPS)
        }

        @Test
        @DisplayName("arctan(-0.001)")
        fun testSmallNegative() {
            Assertions.assertEquals(atan(-0.001), arctanByTaylorSeries(-0.001), EPS)
        }
    }

    @Nested
    @DisplayName("Обработка некорректных входных данных")
    inner class ErrorHandling {
        @ParameterizedTest(name = "x = {0} — вне области сходимости")
        @ValueSource(doubles = [1.01, -1.01, 2.0, -5.0, 100.0])
        fun testOutOfRange(x: Double) {
            assertThrows<IllegalArgumentException> { arctanByTaylorSeries(x) }
        }

        @Test
        @DisplayName("x = NaN — должно вызвать исключение")
        fun testNaN() {
            assertThrows<IllegalArgumentException> { arctanByTaylorSeries(Double.NaN) }
        }

        @Test
        @DisplayName("Отрицательный epsilon — должно вызвать исключение")
        fun testNegativeEpsilon() {
            assertThrows<IllegalArgumentException> { arctanByTaylorSeries(0.5, -1e-5) }
        }

        @Test
        @DisplayName("Нулевой epsilon — должно вызвать исключение")
        fun testZeroEpsilon() {
            assertThrows<IllegalArgumentException> { arctanByTaylorSeries(0.5, 0.0) }
        }
    }

    @Nested
    @DisplayName("Проверка по табличным значениям")
    inner class TableValues {
        @ParameterizedTest(name = "arctan({0}) ≈ {1}")
        @CsvSource(
            "0.0, 0.0",
            "0.57735027, 0.5235987756",   // arctan(1/√3) = π/6
            "1.0, 0.7853981634"    // arctan(1)    = π/4
        )
        fun testKnownValues(x: Double, expected: Double) {
            Assertions.assertEquals(expected, arctanByTaylorSeries(x), 1e-3)
        }
    }
}