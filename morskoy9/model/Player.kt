package model
class Player(val name: String) {
    private val fleet = Fleet()
    private val misses = mutableSetOf<Cell>()
    var shots = 0
        private set
    var hits = 0
        private set
    fun accuracy(): Double = if (shots == 0) 0.0 else hits * 100.0 / shots
    fun status(): String = "$name: выстрелов $shots, попаданий $hits, точность ${"%.1f".format(accuracy())}%"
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
            stateAt(cell) != CellState.SUNK
    fun reset() {
        fleet.reset()
        misses.clear()
        shots = 0
        hits = 0
    }
    fun placeShip(start: Cell, size: Int, direction: Direction): Boolean {
        val type = ShipType.fromSize(size) ?: return false
        return fleet.place(type, start, direction)
    }
    fun livingShips(): List<Ship> = fleet.living()
    fun ship(id: Int): Ship? = fleet.find(id)
    fun manoeuvre(id: Int, action: Manoeuvre, commit: Boolean = true): Boolean = fleet.manoeuvre(id, action, commit)
    fun clearMisses() = misses.clear()
    fun hasShips(): Boolean = fleet.hasShips()
    fun receiveShot(cell: Cell): ShotResult {
        if (!cell.isInside()) return ShotResult.OutOfBounds
        if (!canShootAt(cell)) return ShotResult.AlreadyShot
        val ship = fleet.findAt(cell)
        if (ship != null) return ship.receiveHit(cell)
        misses.add(cell)
        return ShotResult.Miss
    }
    fun recordShot(result: ShotResult) {
        when (result) {
            ShotResult.Miss -> shots++
            ShotResult.Hit, is ShotResult.Sunk -> { shots++; hits++ }
            ShotResult.AlreadyShot -> shots++
            else -> Unit
        }
    }
}
fun neighborsIncludingDiagonals(cell: Cell): List<Cell> = buildList {
    for (dr in -1..1) for (dc in -1..1) {
        if (dr != 0 || dc != 0) add(Cell(cell.row + dr, cell.col + dc))
    }
}
