// Игрок: хранит поле, статистику и управляет своими кораблями.
class Player(val name: String) {

    private val _field = Array(10) { Array(10) { CellState.EMPTY } }
    fun field(): Array<Array<CellState>> = _field

    private var _shots = 0
    private var _hits = 0

    val shots: Int
        get() = _shots
    val hits: Int
        get() = _hits

    fun accuracy(): Double = if (shots == 0) 0.0 else hits * 100.0 / shots

    fun registerShot(hit: Boolean) {
        _shots++
        if (hit) _hits++
    }

    fun status(): String {
        val acc = "%.1f".format(accuracy())
        return "Игрок $name: выстрелов $_shots, попаданий $_hits, точность $acc%"
    }

    fun reset() {
        _shots = 0
        _hits = 0
        for (row in _field) row.fill(CellState.EMPTY)
    }

    // ---------- ПРОВЕРКИ ----------
    fun isInside(row: Int, col: Int): Boolean = row in 0..9 && col in 0..9

    fun canPlaceShip(row: Int, col: Int, size: Int, horizontal: Boolean): Boolean {
        for (i in 0 until size) {
            val r = if (horizontal) row else row + i
            val c = if (horizontal) col + i else col
            if (!isInside(r, c) || _field[r][c] != CellState.EMPTY) return false
            for (dr in -1..1) {
                for (dc in -1..1) {
                    if (isInside(r + dr, c + dc) && _field[r + dr][c + dc] == CellState.SHIP) return false
                }
            }
        }
        return true
    }

    fun hasShips(): Boolean = _field.any { CellState.SHIP in it }

    fun canShootAt(row: Int, col: Int): Boolean {
        if (!isInside(row, col)) return false
        val state = _field[row][col]
        return state != CellState.HIT && state != CellState.MISS
    }

    // ---------- ДЕЙСТВИЯ ----------
    fun placeShip(row: Int, col: Int, size: Int, horizontal: Boolean): Boolean {
        if (!canPlaceShip(row, col, size, horizontal)) return false
        for (i in 0 until size) {
            val r = if (horizontal) row else row + i
            val c = if (horizontal) col + i else col
            _field[r][c] = CellState.SHIP
        }
        return true
    }

    fun shoot(row: Int, col: Int): Boolean {
        if (!canShootAt(row, col)) {
            println("Выстрел невозможен: за границей или сюда уже стреляли.")
            return false
        }
        val hit = _field[row][col] == CellState.SHIP
        _field[row][col] = if (hit) CellState.HIT else CellState.MISS
        registerShot(hit)
        return hit
    }

    // ---------- ПОДСЧЁТ КОРАБЛЕЙ ----------
    fun countShips(): Int = ships().count { ship -> ship.any { it == CellState.SHIP } }

    fun sunkShips(): Int = ships().count { ship -> ship.all { it == CellState.HIT } }

    // Корабли не касаются друг друга, поэтому каждый начинается в клетке,
    // над которой и слева от которой нет палубы.
    private fun ships(): List<List<CellState>> {
        val result = mutableListOf<List<CellState>>()
        for (r in 0..9) {
            for (c in 0..9) {
                if (!isDeck(r, c) || isDeck(r - 1, c) || isDeck(r, c - 1)) continue
                val horizontal = isDeck(r, c + 1)
                val ship = mutableListOf<CellState>()
                var i = r
                var j = c
                while (isDeck(i, j)) {
                    ship.add(_field[i][j])
                    if (horizontal) j++ else i++
                }
                result.add(ship)
            }
        }
        return result
    }

    private fun isDeck(r: Int, c: Int): Boolean =
        isInside(r, c) && (_field[r][c] == CellState.SHIP || _field[r][c] == CellState.HIT)
}
