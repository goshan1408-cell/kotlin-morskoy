private const val RESET = "\u001B[0m"
private const val GREEN = "\u001B[32m"
private const val BLUE = "\u001B[44;97m"
private const val RED = "\u001B[41;97m"
private const val ORANGE = "\u001B[48;5;208;30m"

private const val WIDTH = 33 // видимая ширина одного поля
private const val GAP = "     "

private fun painted(state: CellState): String {
    val style = when (state) {
        CellState.EMPTY -> ""
        CellState.SHIP -> GREEN
        CellState.MISS -> BLUE
        CellState.HIT -> RED
        CellState.SUNK -> ORANGE
    }
    return if (style.isEmpty()) " ${state.symbol} " else "$style ${state.symbol} $RESET"
}

private fun header(): String = "   " + (0 until FIELD_SIZE).joinToString("") { " $it " }

private fun line(player: Player, r: Int, hideShips: Boolean): String =
    "$r  " + (0 until FIELD_SIZE).joinToString("") { c ->
        val state = player.stateAt(Cell(r, c))
        painted(if (hideShips && state == CellState.SHIP) CellState.EMPTY else state)
    }

fun printField(player: Player, hideShips: Boolean) {
    println(header())
    for (r in 0 until FIELD_SIZE) println(line(player, r, hideShips))
}

// Поля рядом, на одной горизонтали
fun printBothFields(player: Player, enemy: Player) {
    println()
    println("   === ВАШЕ ПОЛЕ ===".padEnd(WIDTH) + GAP + "   === ПОЛЕ КОМПЬЮТЕРА ===")
    println(header() + GAP + header())
    for (r in 0 until FIELD_SIZE) {
        println(line(player, r, false) + GAP + line(enemy, r, true))
    }
    println("Кораблей на плаву — у вас: ${player.countShips()}, у компьютера: ${enemy.countShips()}")
}

fun printRules() {
    println("╔══════════════════════════════╗")
    println("║         МОРСКОЙ БОЙ          ║")
    println("╚══════════════════════════════╝")
    println("Поле ${FIELD_SIZE}x$FIELD_SIZE. Корабли: ${FLEET.joinToString()}. Не касаются даже углами.")
    println("Расстановка: 4 2 h или 4 2 v, для однопалубного: 4 2.")
    println("Выстрел: строка и столбец, например 3 5. Выход: quit.")
    println("Цвета: голубой — промах, красный — ранен, оранжевый — убит.")
}
