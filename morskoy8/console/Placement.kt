package console

import model.*

// Возвращает false, если игрок ввёл quit.
fun placePlayerShips(player: Player): Boolean {
    for ((index, size) in FLEET.withIndex()) {
        while (true) {
            println("\nКорабль ${index + 1}/${FLEET.size}, палуб: $size")
            printField(player, false)
            println("Введите строку, столбец и направление носа: w, a, s, d. Пример: 4 2 a")
            val text = readlnOrNull()?.trim()?.lowercase() ?: return false
            if (text == "quit") return false

            val parts = text.split(Regex("\\s+"))
            if (parts.size != 3) {
                println("Нужно три значения, даже для однопалубного. Попробуйте снова.")
                continue
            }
            val row = parts[0].toIntOrNull()
            val col = parts[1].toIntOrNull()
            val direction = when (parts[2]) {
                "w" -> Direction.UP
                "a" -> Direction.LEFT
                "s" -> Direction.DOWN
                "d" -> Direction.RIGHT
                else -> null
            }
            if (row == null || col == null || direction == null) {
                println("Некорректные координаты или направление.")
                continue
            }
            when (player.placeShip(Cell(row, col), size, direction)) {
                ShipPlacementResult.Success -> break
                ShipPlacementResult.OutOfBounds -> println("Корабль выходит за поле.")
                ShipPlacementResult.TouchingShip -> println("Корабль пересекает или касается другого.")
                ShipPlacementResult.InvalidSize -> println("Недопустимый размер корабля.")
            }
        }
    }
    println("Ваш флот готов!")
    return true
}

fun placeEnemyShips(enemy: Player) {
    val maxResets = 100
    repeat(maxResets) {
        enemy.reset()
        val successful = FLEET.shuffled().all { size ->
            val choices = allCells()
                .flatMap { cell -> Direction.entries.map { cell to it } }
                .shuffled()
            choices.any { (start, direction) ->
                enemy.placeShip(start, size, direction) == ShipPlacementResult.Success
            }
        }
        if (successful) {
            println("Компьютер расставил корабли.")
            return
        }
    }
    error("Не удалось расставить корабли компьютера за $maxResets попыток.")
}
