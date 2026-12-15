package model
enum class ShipType(val size: Int) {
    PATROL(1), DESTROYER(2), CRUISER(3), BATTLESHIP(4);
    // Общая функция поиска типа по длине, без создания экземпляра.
    companion object {
        fun fromSize(size: Int): ShipType? = entries.firstOrNull { it.size == size }
    }
}
