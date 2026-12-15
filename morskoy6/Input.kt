// Ввод с клавиатуры.

// Возвращает пару (строка, столбец) или null, если игрок ввёл quit.
fun readCoordinate(): Pair<Int, Int>? {
    while (true) {
        val text = readln().trim()
        if (text.equals("quit", ignoreCase = true)) return null

        val parts = text.split(Regex("\\s+"))
        val r = parts.getOrNull(0)?.toIntOrNull()
        val c = parts.getOrNull(1)?.toIntOrNull()
        if (parts.size == 2 && r != null && c != null && r in 0..9 && c in 0..9) {
            return Pair(r, c)
        }
        println("Ошибка: нужны два числа от 0 до 9 через пробел (или quit).")
    }
}

fun readDifficulty(): Difficulty {
    while (true) {
        println("Выберите сложность: 1 — лёгкая, 2 — средняя, 3 — сложная")
        when (readln().trim()) {
            "1" -> return Difficulty.EASY
            "2" -> return Difficulty.MEDIUM
            "3" -> return Difficulty.HARD
            else -> println("Введите 1, 2 или 3.")
        }
    }
}
