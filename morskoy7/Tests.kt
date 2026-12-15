// Тестовые сценарии из домашнего задания. Если проверка не пройдена, check() остановит программу.
fun runTests() {
    val player = Player("Тест")
    val ai = SmartAI()

    check(player.placeShip(Cell(4, 2), 2, true) == ShipPlacementResult.Success)
    check(player.placeShip(Cell(5, 4), 1, true) == ShipPlacementResult.TouchingShip)
    check(player.placeShip(Cell(0, 9), 2, true) == ShipPlacementResult.OutOfBounds)
    check(player.placeShip(Cell(0, 0), 5, true) == ShipPlacementResult.InvalidSize)

    // ShotResult.Sunk
    val first = player.shoot(Cell(4, 2))
    check(first == ShotResult.Hit)
    ai.onShotResult(Cell(4, 2), first)

    val second = player.shoot(Cell(4, 3))
    check(second == ShotResult.Sunk(listOf(Cell(4, 2), Cell(4, 3))))
    ai.onShotResult(Cell(4, 3), second)

    // Соседние клетки запрещены
    listOf(Cell(3, 1), Cell(3, 4), Cell(4, 1), Cell(4, 4), Cell(5, 2), Cell(5, 3))
        .forEach { check(ai.isForbidden(it)) { "Клетка $it должна быть запрещена" } }
    check(!ai.isForbidden(Cell(4, 5)))

    println("Проверки пройдены.")
}
