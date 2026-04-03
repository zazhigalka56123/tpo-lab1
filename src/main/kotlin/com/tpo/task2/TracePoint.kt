package com.tpo.task2

sealed interface TracePoint {
    enum class Insert : TracePoint { START, TO_EMPTY, UPDATE_MIN, NO_UPDATE, END }
    enum class ExtractMin : TracePoint { START, EMPTY, CHILD_PROMOTE, SINGLE_ROOT, CONSOLIDATE, END }
    enum class Consolidate : TracePoint { START, LINK, END }
    enum class DecreaseKey : TracePoint { START, INVALID, NO_CUT, CUT, UPDATE_MIN, END }
    enum class Cut : TracePoint { CUT, CASCADING_MARK, CASCADING_CUT }
    enum class Delete : TracePoint { START, END }
    enum class Union : TracePoint { START, OTHER_EMPTY, THIS_EMPTY, MERGE, END }
}
