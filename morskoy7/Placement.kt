// Возвращает false, если игрок ввёл quit.
fun placePlayerShips(player: Player): Boolean {
    for ((index, size) in FLEET.withIndex()) {
        while (true) {
            println("\nКорабль ${index + 1}/${FLEET.size}, палуб: $size")
            printField(player, false)
            println(
                if (size == 1) "Введите строку и столбец, например: 4 2"
                else "Введите строку, столбец и направление: 4 2 h (вправо) или 4 2 v (вниз)"
            )
            val text = readlnOrNull()?.trim()?.lowercase() ?: return false
            if (text == "quit") return false

            val parts = text.split(Regex("\\s+"))
            val expected = if (size == 1) 2 else 3
            if (parts.size != expected) {
                println("Нужно значений: $expected. Попробуйте снова.")
                continue
            }
            val row = parts[0].toIntOrNull()
            val col = parts[1].toIntOrNull()
            val direction = if (size == 1) "h" else parts[2]
            if (row == null || col == null || direction !in listOf("h", "v")) {
                println("Некорректные координаты или направление.")
                continue
            }
            when (player.placeShip(Cell(row, col), size, direction == "h")) {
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
                .flatMap { listOf(it to true, it to false) }
                .shuffled()
            choices.any { (start, horizontal) ->
                enemy.placeShip(start, size, horizontal) == ShipPlacementResult.Success
            }
        }
        if (successful) {
            println("Компьютер расставил корабли.")
            return
        }
    }
    error("Не удалось расставить корабли компьютера за $maxResets попыток.")
}
