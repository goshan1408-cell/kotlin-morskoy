package model

class Player(val name: String) {
    private val fleet = Fleet()
    private val misses = mutableSetOf<Cell>()

    // Статистика принадлежит стрелявшему
    var shots = 0
        private set
    var hits = 0
        private set

    fun accuracy(): Double = if (shots == 0) 0.0 else hits * 100.0 / shots

    fun status(): String =
        "$name: выстрелов $shots, попаданий $hits, точность ${"%.1f".format(accuracy())}%"

    fun stateAt(cell: Cell): CellState {
        require(cell.isInside())
        val ship = fleet.findAt(cell)
        return when {
            ship == null -> if (cell in misses) CellState.MISS else CellState.EMPTY
            ship.isSunk -> CellState.SUNK
            ship.isDamaged(cell) -> CellState.HIT
            else -> CellState.SHIP
        }
    }

    fun bowDirection(cell: Cell): Direction? = fleet.bowDirection(cell)

    fun canShootAt(cell: Cell): Boolean = cell.isInside() &&
        stateAt(cell) !in setOf(CellState.HIT, CellState.MISS, CellState.SUNK)

    fun hasShips(): Boolean = fleet.hasShips()

    fun aliveShips(): Int = fleet.aliveCount()

    fun reset() {
        fleet.reset()
        misses.clear()
        shots = 0
        hits = 0
    }

    fun placeShip(start: Cell, size: Int, direction: Direction): ShipPlacementResult {
        val type = ShipType.fromSize(size) ?: return ShipPlacementResult.InvalidSize
        return fleet.place(type, start, direction)
    }

    // Выстрел по своему флоту
    fun receiveShot(cell: Cell): ShotResult {
        if (!cell.isInside()) return ShotResult.OutOfBounds
        if (!canShootAt(cell)) return ShotResult.AlreadyShot
        val ship = fleet.findAt(cell)
        if (ship != null) return ship.receiveHit(cell)
        misses.add(cell)
        return ShotResult.Miss
    }

    // Учёт собственного выстрела
    fun recordShot(result: ShotResult) {
        when (result) {
            ShotResult.Miss -> shots++
            ShotResult.Hit, is ShotResult.Sunk -> {
                shots++
                hits++
            }
            ShotResult.AlreadyShot, ShotResult.OutOfBounds -> Unit
        }
    }
}
