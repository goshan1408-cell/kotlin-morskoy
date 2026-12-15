package console

import model.*

// Домашнее задание, базовый уровень: характеристики кораблей и доступные манёвры.

private fun typeName(type: ShipType): String = when (type) {
    ShipType.PATROL -> "Катер"
    ShipType.DESTROYER -> "Эсминец"
    ShipType.CRUISER -> "Крейсер"
    ShipType.BATTLESHIP -> "Линкор"
}

private fun directionName(direction: Direction): String = when (direction) {
    Direction.UP -> "↑ вверх"
    Direction.DOWN -> "↓ вниз"
    Direction.LEFT -> "← влево"
    Direction.RIGHT -> "→ вправо"
}

private fun manoeuvreName(manoeuvre: Manoeuvre): String = when (manoeuvre) {
    Manoeuvre.FORWARD -> "шаг вперёд"
    Manoeuvre.DOUBLE_FORWARD -> "два шага вперёд"
    Manoeuvre.LEFT -> "поворот налево на 90°"
    Manoeuvre.RIGHT -> "поворот направо на 90°"
    Manoeuvre.ABOUT -> "разворот на 180°"
    Manoeuvre.LEFT_FORWARD -> "поворот налево, затем шаг"
    Manoeuvre.RIGHT_FORWARD -> "поворот направо, затем шаг"
    Manoeuvre.FORWARD_LEFT -> "шаг, затем поворот налево"
    Manoeuvre.FORWARD_RIGHT -> "шаг, затем поворот направо"
}

private fun cellText(cell: Cell): String = "${cell.row} ${cell.col}"

// Краткий список всех живых кораблей
fun printShipList(player: Player) {
    println()
    println("ID  Тип      Нос   Курс       Прочность  Выстрелы")
    for (ship in player.livingShips()) {
        println(
            "${ship.id.toString().padEnd(4)}${typeName(ship.type).padEnd(9)}" +
                "${cellText(ship.position).padEnd(6)}${directionName(ship.direction).padEnd(11)}" +
                "${"${ship.health}/${ship.size}".padEnd(11)}${ship.firepower}"
        )
    }
}

// Подробная карточка выбранного корабля
fun printShipDetails(player: Player, ship: Ship, commands: Map<String, Manoeuvre>) {
    val cells = ship.occupiedCells()
    val damaged = cells.filter { ship.isDamaged(it) }

    println("\n=== ${typeName(ship.type)} #${ship.id} ===")
    println("Палуб: ${ship.size}, прочность: ${ship.health}/${ship.size}")
    println("Выстрелов за залп: ${ship.firepower}")
    println("Нос: ${cellText(ship.position)}, курс: ${directionName(ship.direction)}")
    println("Клетки: ${cells.joinToString { "(${cellText(it)})" }}")
    println(
        "Повреждения: " +
            if (damaged.isEmpty()) "нет" else damaged.joinToString { "(${cellText(it)})" }
    )
    println("Команды:")
    println("  fire — атака")
    for ((command, manoeuvre) in commands) {
        // commit = false: только проверяем, корабль не двигается
        val possible = player.manoeuvre(ship.id, manoeuvre, false)
        val note = if (possible) "" else " (сейчас нельзя: мешает край поля или корабль)"
        println("  ${command.padEnd(3)}— ${manoeuvreName(manoeuvre)}$note")
    }
}
