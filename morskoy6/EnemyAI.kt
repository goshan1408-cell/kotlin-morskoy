// Умный противник: конечный автомат SEARCH (поиск) и HUNT (добивание).

enum class Direction { LEFT, RIGHT, UP, DOWN }

enum class Difficulty { EASY, MEDIUM, HARD }

class EnemyAI(private val target: Player, var difficulty: Difficulty = Difficulty.HARD) {

    private val hits = mutableListOf<Pair<Int, Int>>()
    private var hunting = false
    private val triedDirections = mutableSetOf<Direction>()
    private var lastDirection: Direction? = null
    private var sunkCount = 0

    fun chooseShot(): Pair<Int, Int> {
        lastDirection = null
        if (!hunting) return chooseSearchShot()
        val shot = when (difficulty) {
            Difficulty.EASY -> null
            Difficulty.MEDIUM -> chooseNeighborShot()
            Difficulty.HARD -> chooseHuntShot()
        }
        if (shot != null) return shot
        // Вокруг стрелять некуда: корабль потоплен
        finishShip()
        return chooseSearchShot()
    }

    fun onShotResult(row: Int, col: Int, hit: Boolean) {
        if (hit) {
            hits.add(Pair(row, col))
            // EASY не добивает, поэтому в HUNT не переходит
            hunting = difficulty != Difficulty.EASY
        } else {
            lastDirection?.let { triedDirections.add(it) }
        }
    }

    // Для EASY считать по «сдаче» нельзя, поэтому берём данные поля
    fun countSunkShips(): Int = when {
        difficulty == Difficulty.EASY -> target.sunkShips()
        // последний корабль: игра закончилась раньше, чем ИИ «сдался»
        hits.isNotEmpty() && !target.hasShips() -> sunkCount + 1
        else -> sunkCount
    }

    fun reset() {
        resetHunt()
        sunkCount = 0
    }

    private fun chooseSearchShot(): Pair<Int, Int> {
        val free = mutableListOf<Pair<Int, Int>>()
        for (r in 0..9) {
            for (c in 0..9) {
                if (target.canShootAt(r, c)) free.add(Pair(r, c))
            }
        }
        return free.random()
    }

    private fun neighbors(cell: Pair<Int, Int>): List<Pair<Int, Int>> {
        val (r, c) = cell
        return listOf(Pair(r - 1, c), Pair(r + 1, c), Pair(r, c - 1), Pair(r, c + 1))
    }

    // MEDIUM: любая свободная клетка рядом с попаданиями, без памяти направлений
    private fun chooseNeighborShot(): Pair<Int, Int>? =
        hits.flatMap { neighbors(it) }
            .filter { target.canShootAt(it.first, it.second) }
            .randomOrNull()

    // HARD: одно попадание — вокруг, два и больше — вдоль линии корабля
    private fun chooseHuntShot(): Pair<Int, Int>? {
        if (hits.size < 2) return chooseNeighborShot()

        val row = hits[0].first
        val col = hits[0].second
        val horizontal = hits[1].first == row

        val ends = if (horizontal) {
            listOf(
                Direction.RIGHT to Pair(row, hits.maxOf { it.second } + 1),
                Direction.LEFT to Pair(row, hits.minOf { it.second } - 1)
            )
        } else {
            listOf(
                Direction.DOWN to Pair(hits.maxOf { it.first } + 1, col),
                Direction.UP to Pair(hits.minOf { it.first } - 1, col)
            )
        }

        for ((direction, cell) in ends) {
            if (direction !in triedDirections && target.canShootAt(cell.first, cell.second)) {
                lastDirection = direction
                return cell
            }
        }
        return null
    }

    private fun finishShip() {
        if (hits.isNotEmpty()) sunkCount++
        resetHunt()
    }

    private fun resetHunt() {
        hunting = false
        hits.clear()
        triedDirections.clear()
        lastDirection = null
    }
}
