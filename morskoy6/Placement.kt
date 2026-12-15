// Расстановка кораблей.

private val SHIP_PLAN = listOf(4, 3, 3, 2, 2, 2, 1, 1, 1, 1)

// Возвращает false, если игрок ввёл quit.
fun placePlayerShips(player: Player): Boolean {
    var index = 0
    while (index < SHIP_PLAN.size) {
        val size = SHIP_PLAN[index]
        println()
        println("Корабль ${index + 1} из ${SHIP_PLAN.size}, палуб: $size")
        printField(player, false)

        println("Начальная клетка (строка столбец):")
        val (row, col) = readCoordinate() ?: return false

        var horizontal = true
        if (size > 1) {
            println("Направление (h — вправо, v — вниз):")
            val dir = readln().trim().lowercase()
            if (dir == "quit") return false
            if (dir != "h" && dir != "v") {
                println("Ошибка: направление должно быть h или v.")
                continue
            }
            horizontal = dir == "h"
        }

        if (player.placeShip(row, col, size, horizontal)) {
            println("Корабль поставлен!")
            index++
        } else {
            println("Нельзя поставить корабль здесь. Попробуйте снова.")
        }
    }
    println("Все корабли расставлены!")
    printField(player, false)
    return true
}

// Перебор всех клеток в случайном порядке: не зависает и не повторяется.
fun placeEnemyShips(enemy: Player) {
    val cells = mutableListOf<Pair<Int, Int>>()
    for (r in 0..9) {
        for (c in 0..9) cells.add(Pair(r, c))
    }

    val maxResets = 100
    var resets = 0
    var plan = SHIP_PLAN.shuffled()
    var index = 0
    while (index < plan.size) {
        cells.shuffle()
        val placed = cells.any { (r, c) ->
            val horizontal = listOf(true, false).shuffled()
            horizontal.any { enemy.placeShip(r, c, plan[index], it) }
        }
        if (placed) {
            index++
        } else {
            resets++
            if (resets > maxResets) {
                println("Не удалось расставить корабли компьютера за $maxResets попыток.")
                return
            }
            enemy.reset()
            plan = SHIP_PLAN.shuffled()
            index = 0
        }
    }
    println("Компьютер расставил корабли.")
}
