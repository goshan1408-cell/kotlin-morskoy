package model

class Fleet {
    private val ships = mutableMapOf<Int, Ship>()
    private var nextId = 1

    fun findAt(cell: Cell): Ship? = ships.values.firstOrNull { cell in it.occupiedCells() }

    // Домашнее задание: null, если корабля с таким ID нет
    fun findById(id: Int): Ship? = ships[id]

    // Домашнее задание: количество непотопленных кораблей
    fun aliveCount(): Int = ships.values.count { !it.isSunk }

    fun hasShips(): Boolean = aliveCount() > 0

    fun bowDirection(cell: Cell): Direction? = findAt(cell)?.let { ship ->
        if (ship.position == cell && !ship.isSunk) ship.direction else null
    }

    private fun checkPlacement(ship: Ship): ShipPlacementResult {
        val cells = ship.occupiedCells()
        if (!cells.all { it.isInside() }) return ShipPlacementResult.OutOfBounds
        val touching = cells.any { cell ->
            findAt(cell) != null || neighborsIncludingDiagonals(cell).any { findAt(it) != null }
        }
        return if (touching) ShipPlacementResult.TouchingShip else ShipPlacementResult.Success
    }

    // ID расходуется только после успешной расстановки
    fun place(type: ShipType, start: Cell, direction: Direction): ShipPlacementResult {
        val ship = Ship(nextId, type, start, direction)
        val result = checkPlacement(ship)
        if (result == ShipPlacementResult.Success) {
            ships[nextId] = ship
            nextId++
        }
        return result
    }

    fun reset() {
        ships.clear()
        nextId = 1
    }
}
