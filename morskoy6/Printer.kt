// Всё, что связано с выводом в консоль.

private const val RESET = "\u001B[0m"
private const val GRAY = "\u001B[90m"
private const val GREEN = "\u001B[32m"
private const val RED = "\u001B[31m"
private const val BLUE = "\u001B[34m"

private const val HEADER = "    0 1 2 3 4 5 6 7 8 9    "
private const val TOP = "  ┌─────────────────────┐  "
private const val BOTTOM = "  └─────────────────────┘  "
private const val GAP = "   "

private fun paint(state: CellState): String {
    val color = when (state) {
        CellState.EMPTY -> GRAY
        CellState.SHIP -> GREEN
        CellState.HIT -> RED
        CellState.MISS -> BLUE
    }
    return "$color${state.toChar()}$RESET"
}

private fun row(player: Player, r: Int, hideShips: Boolean): String {
    val cells = player.field()[r].joinToString(" ") { state ->
        paint(if (hideShips && state == CellState.SHIP) CellState.EMPTY else state)
    }
    return "$r │ $cells │  "
}

fun printField(player: Player, hideShips: Boolean) {
    println(HEADER)
    println(TOP)
    for (r in 0..9) println(row(player, r, hideShips))
    println(BOTTOM)
}

fun printBothFields(player: Player, enemy: Player) {
    println()
    println("        ВАШЕ ПОЛЕ".padEnd(HEADER.length) + GAP + "      ПОЛЕ ПРОТИВНИКА")
    println(HEADER + GAP + HEADER)
    println(TOP + GAP + TOP)
    for (r in 0..9) println(row(player, r, false) + GAP + row(enemy, r, true))
    println(BOTTOM + GAP + BOTTOM)
}

fun printStatus(player: Player, enemy: Player) {
    println("Кораблей на плаву — у вас: ${player.countShips()}, у врага: ${enemy.countShips()}")
    println("Потоплено — вами: ${enemy.sunkShips()}, врагом: ${player.sunkShips()}")
}

fun printRules() {
    println(
        """
        ╔══════════════════════════════════════╗
        ║         МОРСКОЙ БОЙ — ПРАВИЛА        ║
        ╚══════════════════════════════════════╝
        Поле 10x10. Координаты: строка и столбец (0-9) через пробел.

        Корабли:  1 x 4 палубы,  2 x 3 палубы,
                  3 x 2 палубы,  4 x 1 палуба.
        Корабли не выходят за поле, не пересекаются
        и не касаются друг друга даже углами.

        ■ корабль   X попадание   o промах   · пусто
        """.trimIndent()
    )
}

// accuracy — статистика выстрелов по полю соперника
fun printResult(moves: Int, player: Player, enemy: Player, ai: EnemyAI) {
    println("Игра длилась $moves ходов.")
    println("Компьютер потопил кораблей: ${ai.countSunkShips()}.")
    println("Ваша точность: ${"%.1f".format(enemy.accuracy())}%")
    println("Точность компьютера: ${"%.1f".format(player.accuracy())}%")
}
