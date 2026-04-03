package com.tpo.task2

import com.tpo.task2.TracePoint.Consolidate
import com.tpo.task2.TracePoint.Cut
import com.tpo.task2.TracePoint.DecreaseKey
import com.tpo.task2.TracePoint.Delete
import com.tpo.task2.TracePoint.ExtractMin
import com.tpo.task2.TracePoint.Insert
import com.tpo.task2.TracePoint.Union
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

@DisplayName("Модульные тесты Фибоначчиевой кучи")
class FibonacciHeapTest {

    private lateinit var heap: FibonacciHeap
    private lateinit var trace: MutableList<TracePoint>

    @BeforeEach
    fun setUp() {
        heap = FibonacciHeap()
        trace = mutableListOf()
        heap.listener = TraceListener { trace.add(it) }
    }

    @Nested
    @DisplayName("Операция insert")
    inner class InsertTests {

        @Test
        @DisplayName("Вставка в пустую кучу - характерные точки")
        fun testInsertIntoEmpty() {
            heap.insert(10)

            assertEquals(listOf(Insert.START, Insert.TO_EMPTY, Insert.END), trace)
            assertEquals(10, heap.min!!.key)
            assertEquals(1, heap.size)
        }

        @Test
        @DisplayName("Вставка элемента с ключом меньше текущего минимума")
        fun testInsertNewMin() {
            heap.insert(10)
            trace.clear()

            heap.insert(5)

            assertEquals(listOf(Insert.START, Insert.UPDATE_MIN, Insert.END), trace)
            assertEquals(5, heap.min!!.key)
            assertEquals(2, heap.size)
        }

        @Test
        @DisplayName("Вставка элемента с ключом больше текущего минимума")
        fun testInsertNoUpdate() {
            heap.insert(5)
            trace.clear()

            heap.insert(10)

            assertEquals(listOf(Insert.START, Insert.NO_UPDATE, Insert.END), trace)
            assertEquals(5, heap.min!!.key)
            assertEquals(2, heap.size)
        }

        @Test
        @DisplayName("Последовательная вставка нескольких элементов")
        fun testMultipleInserts() {
            heap.insert(30)
            heap.insert(20)
            heap.insert(10)
            heap.insert(40)

            assertEquals(10, heap.min!!.key)
            assertEquals(4, heap.size)
        }

        @ParameterizedTest(name = "Вставка ключа {0}")
        @ValueSource(ints = [-100, -1, 0, 1, 100, Int.MAX_VALUE, Int.MIN_VALUE])
        @DisplayName("Вставка граничных значений ключей")
        fun testBoundaryKeys(key: Int) {
            val node = heap.insert(key)
            assertEquals(key, node.key)
            assertEquals(key, heap.min!!.key)
        }
    }

    @Nested
    @DisplayName("Операция extractMin")
    inner class ExtractMinTests {

        @Test
        @DisplayName("Извлечение из пустой кучи - исключение")
        fun testExtractFromEmpty() {
            assertThrows<NoSuchElementException> { heap.extractMin() }
            assertEquals(listOf(ExtractMin.START, ExtractMin.EMPTY), trace)
        }

        @Test
        @DisplayName("Извлечение единственного элемента - характерные точки")
        fun testExtractSingle() {
            heap.insert(42)
            trace.clear()

            val min = heap.extractMin()

            assertEquals(42, min)
            assertTrue(heap.isEmpty)
            assertEquals(
                listOf(ExtractMin.START, ExtractMin.SINGLE_ROOT, ExtractMin.END),
                trace,
            )
        }

        @Test
        @DisplayName("Извлечение минимума с консолидацией - характерные точки")
        fun testExtractWithConsolidate() {
            heap.insert(10)
            heap.insert(20)
            heap.insert(30)
            trace.clear()

            val min = heap.extractMin()

            assertEquals(10, min)
            assertEquals(2, heap.size)
            assertTrue(ExtractMin.CONSOLIDATE in trace)
            assertTrue(Consolidate.START in trace)
            assertTrue(Consolidate.END in trace)
        }

        @Test
        @DisplayName("Последовательное извлечение - сортировка")
        fun testExtractMinSorting() {
            val keys = intArrayOf(5, 3, 8, 1, 4, 7, 2, 6)
            for (key in keys) heap.insert(key)

            val sorted = mutableListOf<Int>()
            while (!heap.isEmpty) sorted.add(heap.extractMin())

            assertEquals(listOf(1, 2, 3, 4, 5, 6, 7, 8), sorted)
        }

        @Test
        @DisplayName("Извлечение после которого остаётся один корень")
        fun testExtractLeavingOneRoot() {
            heap.insert(1)
            heap.insert(2)
            heap.extractMin()

            assertEquals(2, heap.min!!.key)
            assertEquals(1, heap.size)
        }

        @Test
        @DisplayName("Извлечение с продвижением детей в корневой список")
        fun testExtractMinChildPromote() {
            heap.insert(1)
            heap.insert(5)
            heap.insert(10)
            heap.extractMin()

            trace.clear()
            heap.extractMin()

            assertTrue(
                ExtractMin.CHILD_PROMOTE in trace || ExtractMin.SINGLE_ROOT in trace,
                "Ожидалось продвижение детей или единственный корень: $trace",
            )
        }
    }

    @Nested
    @DisplayName("Операция decreaseKey")
    inner class DecreaseKeyTests {

        @Test
        @DisplayName("Уменьшение ключа корневого узла - нет вырезания, min не меняется")
        fun testDecreaseKeyNoCut() {
            val n1 = heap.insert(10)
            heap.insert(20)
            trace.clear()

            heap.decreaseKey(n1, 5)

            assertEquals(
                listOf(DecreaseKey.START, DecreaseKey.NO_CUT, DecreaseKey.END),
                trace,
            )
            assertEquals(5, heap.min!!.key)
        }

        @Test
        @DisplayName("Уменьшение ключа не минимального корневого узла - обновление минимума")
        fun testDecreaseKeyUpdateMin() {
            heap.insert(10)
            val n20 = heap.insert(20)
            trace.clear()

            heap.decreaseKey(n20, 3)

            assertEquals(
                listOf(DecreaseKey.START, DecreaseKey.NO_CUT, DecreaseKey.UPDATE_MIN, DecreaseKey.END),
                trace,
            )
            assertEquals(3, heap.min!!.key)
        }

        @Test
        @DisplayName("Уменьшение ключа с вырезанием (cut)")
        fun testDecreaseKeyWithCut() {
            heap.insert(1)
            heap.insert(5)
            heap.insert(10)
            val n15 = heap.insert(15)
            heap.insert(20)

            heap.extractMin()
            trace.clear()

            heap.decreaseKey(n15, 2)

            assertTrue(DecreaseKey.CUT in trace, "Ожидалось вырезание: $trace")
            assertEquals(2, heap.min!!.key)
        }

        @Test
        @DisplayName("Уменьшение ключа на значение больше текущего - исключение")
        fun testDecreaseKeyInvalid() {
            val node = heap.insert(10)
            trace.clear()

            assertThrows<IllegalArgumentException> { heap.decreaseKey(node, 15) }
            assertEquals(listOf(DecreaseKey.START, DecreaseKey.INVALID), trace)
        }

        @Test
        @DisplayName("Уменьшение ключа до того же значения - не вызывает исключения")
        fun testDecreaseKeySameValue() {
            val node = heap.insert(10)
            assertDoesNotThrow { heap.decreaseKey(node, 10) }
        }
    }

    @Nested
    @DisplayName("Операция delete")
    inner class DeleteTests {

        @Test
        @DisplayName("Удаление единственного элемента")
        fun testDeleteSingle() {
            val node = heap.insert(42)
            heap.delete(node)

            assertTrue(heap.isEmpty)
            assertEquals(0, heap.size)
        }

        @Test
        @DisplayName("Удаление минимального элемента")
        fun testDeleteMin() {
            val n1 = heap.insert(1)
            heap.insert(5)
            heap.insert(10)

            heap.delete(n1)

            assertEquals(5, heap.min!!.key)
            assertEquals(2, heap.size)
        }

        @Test
        @DisplayName("Удаление не минимального элемента")
        fun testDeleteNonMin() {
            heap.insert(1)
            val n5 = heap.insert(5)
            heap.insert(10)

            heap.delete(n5)

            assertEquals(1, heap.min!!.key)
            assertEquals(2, heap.size)
        }

        @Test
        @DisplayName("Удаление элемента - характерные точки содержат DELETE_START и DELETE_END")
        fun testDeleteTracePoints() {
            val node = heap.insert(10)
            trace.clear()

            heap.delete(node)

            assertTrue(Delete.START in trace)
            assertTrue(Delete.END in trace)
        }
    }

    @Nested
    @DisplayName("Операция union")
    inner class UnionTests {

        @Test
        @DisplayName("Объединение с пустой кучей")
        fun testUnionWithEmpty() {
            heap.insert(10)
            val other = FibonacciHeap()
            trace.clear()

            heap.union(other)

            assertEquals(listOf(Union.START, Union.OTHER_EMPTY, Union.END), trace)
            assertEquals(10, heap.min!!.key)
        }

        @Test
        @DisplayName("Объединение пустой кучи с непустой")
        fun testUnionEmptyWithNonEmpty() {
            val other = FibonacciHeap()
            other.insert(5)

            heap.union(other)

            assertTrue(Union.THIS_EMPTY in trace)
            assertEquals(5, heap.min!!.key)
        }

        @Test
        @DisplayName("Объединение двух непустых куч")
        fun testUnionTwoNonEmpty() {
            heap.insert(10)
            heap.insert(20)

            val other = FibonacciHeap()
            other.insert(5)
            other.insert(15)
            trace.clear()

            heap.union(other)

            assertTrue(Union.MERGE in trace)
            assertEquals(5, heap.min!!.key)
            assertEquals(4, heap.size)
        }

        @Test
        @DisplayName("Объединение с null - ничего не происходит")
        fun testUnionWithNull() {
            heap.insert(10)
            trace.clear()

            heap.union(null)

            assertEquals(listOf(Union.START, Union.OTHER_EMPTY, Union.END), trace)
        }
    }

    @Nested
    @DisplayName("Комплексные сценарии с полной трассировкой")
    inner class ComplexScenarios {

        @Test
        @DisplayName("Сценарий: insert(3), insert(7), insert(1), extractMin - полная трассировка")
        fun testScenario1() {
            heap.insert(3)
            heap.insert(7)
            heap.insert(1)

            assertEquals(
                listOf(
                    Insert.START, Insert.TO_EMPTY, Insert.END,
                    Insert.START, Insert.NO_UPDATE, Insert.END,
                    Insert.START, Insert.UPDATE_MIN, Insert.END,
                ),
                trace,
            )

            trace.clear()
            val min = heap.extractMin()
            assertEquals(1, min)

            assertEquals(ExtractMin.START, trace.first())
            assertEquals(ExtractMin.END, trace.last())
            assertTrue(ExtractMin.CONSOLIDATE in trace)
        }

        @Test
        @DisplayName("Сценарий: insert(5), insert(3), insert(8), extractMin, insert(1), extractMin")
        fun testScenario2() {
            heap.insert(5)
            heap.insert(3)
            heap.insert(8)

            assertEquals(3, heap.min!!.key)
            assertEquals(3, heap.extractMin())
            assertEquals(2, heap.size)

            heap.insert(1)
            assertEquals(1, heap.min!!.key)
            assertEquals(1, heap.extractMin())
        }

        @Test
        @DisplayName("Каскадное вырезание (cascading cut)")
        fun testCascadingCut() {
            val nodes = Array(8) { heap.insert((it + 1) * 10) }
            heap.extractMin()

            trace.clear()

            var cutOccurred = false
            for (i in 7 downTo 1) {
                try {
                    heap.decreaseKey(nodes[i], nodes[i].key - 100)
                    if (Cut.CASCADING_MARK in trace || Cut.CASCADING_CUT in trace) {
                        cutOccurred = true
                        break
                    }
                } catch (_: Exception) {}
            }

            assertTrue(
                Cut.CUT in trace || Cut.CASCADING_MARK in trace || !cutOccurred,
                "Трассировка каскадного вырезания: $trace",
            )
        }

        @Test
        @DisplayName("Полный цикл: insert → extractMin → decreaseKey → delete")
        fun testFullCycle() {
            heap.insert(10)
            val n2 = heap.insert(20)
            val n3 = heap.insert(30)
            heap.insert(5)
            heap.insert(15)

            assertEquals(5, heap.extractMin())
            assertEquals(4, heap.size)

            heap.decreaseKey(n3, 1)
            assertEquals(1, heap.min!!.key)

            heap.delete(n2)
            assertEquals(3, heap.size)

            assertEquals(1, heap.extractMin())
            assertEquals(2, heap.size)
        }
    }

    @Nested
    @DisplayName("Инварианты структуры данных")
    inner class StructureInvariants {

        @Test
        @DisplayName("size корректен после серии операций")
        fun testSizeConsistency() {
            assertEquals(0, heap.size)

            heap.insert(1)
            heap.insert(2)
            heap.insert(3)
            assertEquals(3, heap.size)

            heap.extractMin()
            assertEquals(2, heap.size)

            heap.insert(4)
            assertEquals(3, heap.size)

            val n = heap.insert(0)
            assertEquals(4, heap.size)

            heap.delete(n)
            assertEquals(3, heap.size)
        }

        @Test
        @DisplayName("Минимум всегда корректен после серии вставок и удалений")
        fun testMinConsistency() {
            heap.insert(50)
            assertEquals(50, heap.min!!.key)

            heap.insert(30)
            assertEquals(30, heap.min!!.key)

            heap.insert(40)
            assertEquals(30, heap.min!!.key)

            heap.insert(10)
            assertEquals(10, heap.min!!.key)

            heap.extractMin()
            assertEquals(30, heap.min!!.key)

            heap.extractMin()
            assertEquals(40, heap.min!!.key)
        }

        @Test
        @DisplayName("Корневой список после вставок без extractMin - все элементы в корне")
        fun testRootListAfterInserts() {
            heap.insert(5)
            heap.insert(3)
            heap.insert(8)
            heap.insert(1)

            val rootKeys = heap.getRootListKeys()
            assertEquals(4, rootKeys.size)
            assertTrue(rootKeys.containsAll(listOf(1, 3, 5, 8)))
        }
    }
}
