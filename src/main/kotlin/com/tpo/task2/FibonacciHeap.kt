package com.tpo.task2

import com.tpo.task2.TracePoint.Consolidate
import com.tpo.task2.TracePoint.Cut
import com.tpo.task2.TracePoint.DecreaseKey
import com.tpo.task2.TracePoint.Delete
import com.tpo.task2.TracePoint.ExtractMin
import com.tpo.task2.TracePoint.Insert
import com.tpo.task2.TracePoint.Union
import kotlin.math.floor
import kotlin.math.ln

class FibonacciHeap {

    class Node(var key: Int) {
        var degree: Int = 0
        var mark: Boolean = false
        var parent: Node? = null
        var child: Node? = null
        var left: Node = this
        var right: Node = this
    }

    var min: Node? = null
        private set

    var size: Int = 0
        private set

    var listener: TraceListener? = null

    val isEmpty: Boolean get() = min == null

    private fun trace(point: TracePoint) {
        listener?.onTrace(point)
    }

    fun insert(key: Int): Node {
        trace(Insert.START)

        val node = Node(key)
        val m = min
        if (m == null) {
            trace(Insert.TO_EMPTY)
            min = node
        } else {
            addToRootList(node)
            if (key < m.key) {
                trace(Insert.UPDATE_MIN)
                min = node
            } else {
                trace(Insert.NO_UPDATE)
            }
        }
        size++

        trace(Insert.END)
        return node
    }

    fun extractMin(): Int {
        trace(ExtractMin.START)

        val z = min ?: run {
            trace(ExtractMin.EMPTY)
            throw NoSuchElementException("Куча пуста")
        }

        val minKey = z.key

        z.child?.let {
            trace(ExtractMin.CHILD_PROMOTE)
            val children = listNodes(it)
            for (child in children) {
                addToRootList(child)
                child.parent = null
            }
        }

        removeFromRootList(z)

        if (z === z.right) {
            trace(ExtractMin.SINGLE_ROOT)
            min = null
        } else {
            trace(ExtractMin.CONSOLIDATE)
            min = z.right
            consolidate()
        }

        size--
        trace(ExtractMin.END)
        return minKey
    }

    fun decreaseKey(x: Node, newKey: Int) {
        trace(DecreaseKey.START)

        if (newKey > x.key) {
            trace(DecreaseKey.INVALID)
            throw IllegalArgumentException("Новый ключ больше текущего")
        }

        x.key = newKey
        val y = x.parent

        if (y != null && x.key < y.key) {
            trace(DecreaseKey.CUT)
            cut(x, y)
            cascadingCut(y)
        } else {
            trace(DecreaseKey.NO_CUT)
        }

        if (x.key < min!!.key) {
            trace(DecreaseKey.UPDATE_MIN)
            min = x
        }

        trace(DecreaseKey.END)
    }

    fun delete(x: Node) {
        trace(Delete.START)
        decreaseKey(x, Int.MIN_VALUE)
        extractMin()
        trace(Delete.END)
    }

    fun union(other: FibonacciHeap?) {
        trace(Union.START)

        if (other == null || other.min == null) {
            trace(Union.OTHER_EMPTY)
            trace(Union.END)
            return
        }

        val thisMin = this.min
        if (thisMin == null) {
            trace(Union.THIS_EMPTY)
            this.min = other.min
            this.size = other.size
            trace(Union.END)
            return
        }

        trace(Union.MERGE)
        val otherMin = other.min!!
        val thisRight = thisMin.right
        val otherLeft = otherMin.left

        thisMin.right = otherMin
        otherMin.left = thisMin
        thisRight.left = otherLeft
        otherLeft.right = thisRight

        if (otherMin.key < thisMin.key) {
            this.min = otherMin
        }

        this.size += other.size
        trace(Union.END)
    }

    fun getRootListKeys(): List<Int> {
        val m = min ?: return emptyList()
        return listNodes(m).map { it.key }
    }

    private fun addToRootList(node: Node) {
        val m = min!!
        node.left = m
        node.right = m.right
        m.right.left = node
        m.right = node
    }

    private fun removeFromRootList(node: Node) {
        node.left.right = node.right
        node.right.left = node.left
    }

    private fun consolidate() {
        trace(Consolidate.START)
        val maxDegree = floor(ln(size.toDouble()) / ln(1.618)).toInt() + 2
        val a = arrayOfNulls<Node>(maxDegree + 1)

        val rootList = listNodes(min!!)

        for (w in rootList) {
            var x = w
            var d = x.degree
            while (d < a.size && a[d] != null) {
                var y = a[d]!!
                if (x.key > y.key) {
                    val temp = x; x = y; y = temp
                }
                trace(Consolidate.LINK)
                link(y, x)
                a[d] = null
                d++
            }
            if (d < a.size) {
                a[d] = x
            }
        }

        min = null
        for (node in a) {
            if (node != null) {
                val m = min
                if (m == null) {
                    node.left = node
                    node.right = node
                    min = node
                } else {
                    addToRootList(node)
                    if (node.key < m.key) {
                        min = node
                    }
                }
            }
        }
        trace(Consolidate.END)
    }

    private fun link(child: Node, parent: Node) {
        removeFromRootList(child)
        child.left = child
        child.right = child

        val pc = parent.child
        if (pc == null) {
            parent.child = child
        } else {
            child.left = pc
            child.right = pc.right
            pc.right.left = child
            pc.right = child
        }
        child.parent = parent
        parent.degree++
        child.mark = false
    }

    private fun cut(x: Node, y: Node) {
        trace(Cut.CUT)
        if (x.right === x) {
            y.child = null
        } else {
            x.left.right = x.right
            x.right.left = x.left
            if (y.child === x) {
                y.child = x.right
            }
        }
        y.degree--

        addToRootList(x)
        x.parent = null
        x.mark = false
    }

    private fun cascadingCut(y: Node) {
        val z = y.parent
        if (z != null) {
            if (!y.mark) {
                trace(Cut.CASCADING_MARK)
                y.mark = true
            } else {
                trace(Cut.CASCADING_CUT)
                cut(y, z)
                cascadingCut(z)
            }
        }
    }

    private fun listNodes(start: Node): List<Node> {
        val nodes = mutableListOf<Node>()
        var current = start
        do {
            nodes.add(current)
            current = current.right
        } while (current !== start)
        return nodes
    }
}
