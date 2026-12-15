package ai

import model.*

// Противники компьютера. Они не видят поле игрока, а знают только ответы на выстрелы.
interface Shooter {
    fun chooseShot(): Cell?
    fun onShotResult(cell: Cell, result: ShotResult)
    fun reset()
    fun diagnostics(): String
}

// Лёгкий уровень: случайные выстрелы без повторов.
class RandomAI : Shooter {
    private val fired = mutableSetOf<Cell>()

    override fun chooseShot(): Cell? = allCells().filter { it !in fired }.randomOrNull()

    override fun onShotResult(cell: Cell, result: ShotResult) {
        fired.add(cell)
    }

    override fun reset() = fired.clear()

    override fun diagnostics(): String = "доступно клеток: ${allCells().size - fired.size}"
}

// Сложный уровень: добивает корабли и не стреляет вокруг потопленных.
class SmartAI : Shooter {
    private val fired = mutableSetOf<Cell>()
    private val forbidden = mutableSetOf<Cell>()
    private val wounded = mutableSetOf<Cell>()

    private fun candidates(): List<Cell> =
        allCells().filter { it !in fired && it !in forbidden }

    override fun chooseShot(): Cell? {
        val candidates = candidates()
        if (candidates.isEmpty()) return null
        if (wounded.isNotEmpty()) {
            val available = candidates.toSet()
            val hunt = huntCandidates().firstOrNull { it in available }
            if (hunt != null) return hunt
        }
        // Шахматный поиск: корабли длиной от 2 палуб занимают клетки обоих цветов
        val checkerboard = candidates.filter { (it.row + it.col) % 2 == 0 }
        return checkerboard.ifEmpty { candidates }.random()
    }

    private fun huntCandidates(): List<Cell> {
        val first = wounded.first()
        if (wounded.size == 1) {
            return Direction.entries.map { Cell(first.row + it.dr, first.col + it.dc) }
        }
        return if (wounded.all { it.row == first.row }) {
            listOf(
                Cell(first.row, wounded.maxOf { it.col } + 1),
                Cell(first.row, wounded.minOf { it.col } - 1)
            )
        } else {
            listOf(
                Cell(wounded.maxOf { it.row } + 1, first.col),
                Cell(wounded.minOf { it.row } - 1, first.col)
            )
        }
    }

    override fun onShotResult(cell: Cell, result: ShotResult) {
        when (result) {
            ShotResult.Miss -> fired.add(cell)
            ShotResult.Hit -> {
                fired.add(cell)
                wounded.add(cell)
                // По диагонали от раненой палубы кораблей быть не может
                neighborsIncludingDiagonals(cell)
                    .filter { it.isInside() && it.row != cell.row && it.col != cell.col }
                    .forEach { forbidden.add(it) }
            }
            is ShotResult.Sunk -> {
                fired.add(cell)
                result.cells.flatMap(::neighborsIncludingDiagonals)
                    .filter { it.isInside() && it !in result.cells }
                    .forEach { forbidden.add(it) }
                wounded.removeAll(result.cells.toSet())
            }
            ShotResult.AlreadyShot, ShotResult.OutOfBounds -> Unit
        }
    }

    fun isForbidden(cell: Cell): Boolean = cell in forbidden

    override fun reset() {
        fired.clear()
        forbidden.clear()
        wounded.clear()
    }

    override fun diagnostics(): String =
        "доступно клеток: ${candidates().size}, запрещено: ${forbidden.size}"
}
