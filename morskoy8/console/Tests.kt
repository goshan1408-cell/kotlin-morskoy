package console

import ai.SmartAI
import model.*

// Если проверка не пройдена, check() остановит программу.
fun runTests() {
    val player = Player("Тест")
    val ai = SmartAI()

    check(player.placeShip(Cell(4, 2), 2, Direction.LEFT) == ShipPlacementResult.Success)
    check(player.placeShip(Cell(5, 4), 1, Direction.LEFT) == ShipPlacementResult.TouchingShip)
    check(player.placeShip(Cell(0, 9), 2, Direction.LEFT) == ShipPlacementResult.OutOfBounds)
    check(player.placeShip(Cell(0, 0), 5, Direction.LEFT) == ShipPlacementResult.InvalidSize)

    val first = player.receiveShot(Cell(4, 2))
    check(first == ShotResult.Hit)
    ai.onShotResult(Cell(4, 2), first)

    val second = player.receiveShot(Cell(4, 3))
    check(second == ShotResult.Sunk(listOf(Cell(4, 2), Cell(4, 3))))
    ai.onShotResult(Cell(4, 3), second)

    listOf(Cell(3, 1), Cell(3, 4), Cell(4, 1), Cell(4, 4), Cell(5, 2), Cell(5, 3))
        .forEach { check(ai.isForbidden(it)) { "Клетка $it должна быть запрещена" } }

    // Домашнее задание 8: пустой флот и уничтоженный корабль
    val fleet = Fleet()
    check(fleet.aliveCount() == 0)
    check(fleet.findById(1) == null)

    check(fleet.place(ShipType.DESTROYER, Cell(0, 0), Direction.LEFT) == ShipPlacementResult.Success)
    val ship = checkNotNull(fleet.findById(1))
    check(fleet.aliveCount() == 1)
    ship.occupiedCells().forEach { ship.receiveHit(it) }
    check(fleet.aliveCount() == 0)

    println("Проверки пройдены.")
}
