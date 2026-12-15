// Состояние одной клетки поля.
enum class CellState {
    EMPTY,  // пусто
    SHIP,   // палуба корабля
    HIT,    // попадание
    MISS;   // промах

    fun toChar(): Char = when (this) {
        EMPTY -> '·'
        SHIP -> '■'
        HIT -> 'X'
        MISS -> 'o'
    }
}
