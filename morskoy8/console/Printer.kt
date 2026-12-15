package console

import model.*

private const val RESET = "\u001B[0m"
private const val BLUE = "\u001B[104;97m"
private const val GREEN = "\u001B[42;97m"
private const val RED = "\u001B[41;97m"
private const val ORANGE = "\u001B[48;5;208;30m"

private const val GAP = "     "

private fun painted(state: CellState, symbol: Char = state.symbol): String {
    val style = when (state) {
        CellState.EMPTY -> ""
        CellState.SHIP -> GREEN
        CellState.MISS -> BLUE
        CellState.HIT -> RED
        CellState.SUNK -> ORANGE
    }
    return if (style.isEmpty()) " $symbol " else "$style $symbol $RESET"
}

private fun header(): String = "   " + (0 until FIELD_SIZE).joinToString("") { " $it " }

private fun fieldRow(player: Player, row: Int, hideShips: Boolean): String =
    "$row  " + (0 until FIELD_SIZE).joinToString("") { col ->
        val cell = Cell(row, col)
        val state = player.stateAt(cell)
        val visible = if (hideShips && state == CellState.SHIP) CellState.EMPTY else state
        // Нос показываем только у своих целых палуб
        val bow = if (visible == CellState.SHIP) player.bowDirection(cell) else null
        val symbol = when (bow) {
            Direction.UP -> '↑'
            Direction.DOWN -> '↓'
            Direction.LEFT -> '←'
            Direction.RIGHT -> '→'
            null -> visible.symbol
        }
        painted(visible, symbol)
    }

fun printField(player: Player, hideShips: Boolean) {
    println(header())
    for (row in 0 until FIELD_SIZE) println(fieldRow(player, row, hideShips))
}

fun printBothFields(player: Player, enemy: Player) {
    println()
    println("   === ВАШЕ ПОЛЕ ===".padEnd(header().length) + GAP + "   === ПОЛЕ КОМПЬЮТЕРА ===")
    println(header() + GAP + header())
    for (row in 0 until FIELD_SIZE) {
        println(fieldRow(player, row, false) + GAP + fieldRow(enemy, row, true))
    }
    println("Кораблей на плаву — у вас: ${player.aliveShips()}, у компьютера: ${enemy.aliveShips()}")
}

fun printRules() {
    println("╔══════════════════════════════╗")
    println("║         МОРСКОЙ БОЙ          ║")
    println("╚══════════════════════════════╝")
    println("Поле ${FIELD_SIZE}x$FIELD_SIZE. Корабли: ${FLEET.joinToString()}. Не касаются даже углами.")
    println("Расстановка: строка, столбец носа и куда он смотрит (w вверх, a влево, s вниз, d вправо).")
    println("Корпус идёт позади носа: 4 2 a — нос в (4, 2), корпус вправо.")
    println("Выстрел: строка и столбец, например 3 5. Выход: quit.")
    println("Промах передаёт ход, попадание даёт ещё выстрел.")
    println("После выстрела компьютера ответьте: м — мимо, р — ранен, у — убит.")
    println(
        "${painted(CellState.SHIP)} палуба  ${painted(CellState.MISS)} промах  " +
            "${painted(CellState.HIT)} ранен  ${painted(CellState.SUNK)} убит"
    )
}
