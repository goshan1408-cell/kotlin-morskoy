package model
class Fleet {
    // Ключ — уникальный в пределах флота ID, значение — корабль.
    private val ships = mutableMapOf<Int, Ship>()
    private var nextId = 1
    // null означает, что клетка не занята ни одним кораблём.
    fun findAt(cell: Cell): Ship? = ships.values.firstOrNull { cell in it.occupiedCells() }
    fun bowDirection(cell: Cell): Direction? = findAt(cell)?.let { ship ->
        if (ship.position == cell && !ship.isSunk) ship.direction else null
    }
    fun hasShips(): Boolean = ships.values.any { !it.isSunk }
    // Проверяем каждую палубу и все соседние клетки.
    fun canPlace(ship: Ship): Boolean = ship.occupiedCells().all { cell ->
        cell.isInside() && findAt(cell) == null &&
                neighborsIncludingDiagonals(cell).none { findAt(it) != null }
    }
    // ID расходуется только после успешной расстановки.
    fun place(type: ShipType, start: Cell, direction: Direction): Boolean {
        val ship = when (type) {
            ShipType.PATROL -> PatrolBoat(nextId, start, direction)
            ShipType.DESTROYER -> Destroyer(nextId, start, direction)
            ShipType.CRUISER -> Cruiser(nextId, start, direction)
            ShipType.BATTLESHIP -> Battleship(nextId, start, direction)
        }
        if (!canPlace(ship)) return false
        ships[nextId] = ship
        nextId++
        return true
    }
    fun living(): List<Ship> = ships.values.filter { !it.isSunk }
    fun find(id: Int): Ship? = ships[id]
    // Проверяем все промежуточные положения, не изменяя корабль.
    fun manoeuvre(id: Int, action: Manoeuvre, commit: Boolean = true): Boolean {
        val ship = find(id) ?: return false
        if (ship.isSunk || action !in ship.manoeuvres()) return false
        var pose = Pose(ship.position, ship.direction)
        val steps = when (action) {
            Manoeuvre.DOUBLE_FORWARD -> listOf(Manoeuvre.FORWARD, Manoeuvre.FORWARD)
            Manoeuvre.LEFT_FORWARD -> listOf(Manoeuvre.LEFT, Manoeuvre.FORWARD)
            Manoeuvre.RIGHT_FORWARD -> listOf(Manoeuvre.RIGHT, Manoeuvre.FORWARD)
            Manoeuvre.FORWARD_LEFT -> listOf(Manoeuvre.FORWARD, Manoeuvre.LEFT)
            Manoeuvre.FORWARD_RIGHT -> listOf(Manoeuvre.FORWARD, Manoeuvre.RIGHT)
            else -> listOf(action)
        }
        val obstacles = ships.values.filter { it.id != id }.flatMap { it.occupiedCells() }.toSet()
        for (step in steps) {
            pose = when (step) {
                Manoeuvre.FORWARD -> pose.copy(position = Cell(
                    pose.position.row + pose.direction.dr, pose.position.col + pose.direction.dc))
                Manoeuvre.LEFT -> pose.copy(direction = pose.direction.left())
                Manoeuvre.RIGHT -> pose.copy(direction = pose.direction.right())
                Manoeuvre.ABOUT -> pose.copy(direction = pose.direction.left().left())
                else -> error("Ожидался элементарный манёвр")
            }
            if (!ship.occupiedCells(pose).all { cell -> cell.isInside() &&
                    cell !in obstacles && neighborsIncludingDiagonals(cell).none { it in obstacles } }) return false
        }
        if (commit) ship.relocate(pose)
        return true
    }
    // Возвращаем флот в начальное состояние.
    fun reset() {
        ships.clear()
        nextId = 1
    }
}
