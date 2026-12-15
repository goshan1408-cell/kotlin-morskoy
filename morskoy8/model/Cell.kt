package model

const val FIELD_SIZE = 10
val FLEET = listOf(4, 3, 3, 2, 2, 2, 1, 1, 1, 1)

// Координата клетки. data class сравнивает клетки по значениям.
data class Cell(val row: Int, val col: Int) {
    fun isInside(): Boolean = row in 0 until FIELD_SIZE && col in 0 until FIELD_SIZE
}

enum class Direction(val dr: Int, val dc: Int) {
    UP(-1, 0), DOWN(1, 0), LEFT(0, -1), RIGHT(0, 1)
}

fun allCells(): List<Cell> = (0 until FIELD_SIZE).flatMap { r ->
    (0 until FIELD_SIZE).map { c -> Cell(r, c) }
}

fun neighborsIncludingDiagonals(cell: Cell): List<Cell> = buildList {
    for (dr in -1..1) for (dc in -1..1) {
        if (dr != 0 || dc != 0) add(Cell(cell.row + dr, cell.col + dc))
    }
}
