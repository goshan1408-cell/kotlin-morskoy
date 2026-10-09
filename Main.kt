fun createEmptyField(size: Int = 10): Array<CharArray> =
    Array(size = size) { CharArray(size = size) { '.' } }

fun printField(field: Array<CharArray>, title: String, showShips: Boolean = true, debug: Boolean = false) {
    if (debug) {
        println("=== $title (debug) ===")
        val divider = "  " + "+---".repeat(field.size) + "+"
        for (r in field.indices) {
            println(divider)
            print("$r |")
            for (c in field[r].indices) {
                val cell = field[r][c]
                val displayCell = if (!showShips && cell == '#') '.' else cell
                print(" $displayCell |")
            }
            println()
        }
        println(divider)
    } else {
        println("=== $title ===")
        print("  ")
        for (c in field.indices) print("$c ")
        println()
        for (r in field.indices) {
            print("$r ")
            for (c in field[r].indices) {
                val cell = field[r][c]
                val displayCell = if (!showShips && cell == '#') '.' else cell
                print("$displayCell ")
            }
            println()
        }
    }
}

fun printBothFields(player: Array<CharArray>, enemy: Array<CharArray>, showEnemyShips: Boolean = false) {
    if (player.size != enemy.size) {
        println("Ошибка: поля должны быть одинакового размера!")
        return
    }

    println("=== Ваше поле ===          === Поле противника ===")
    print("  ")
    for (c in player.indices) print("$c ")
    print("    ")
    print("  ")
    for (c in enemy.indices) print("$c ")
    println()
    for (r in player.indices) {
        print("$r ")
        for (c in player[r].indices) {
            print("${player[r][c]} ")
        }
        print("    ")
        print("$r ")
        for (c in enemy[r].indices) {
            val cell = enemy[r][c]
            val displayCell = if (!showEnemyShips && cell == '#') '.' else cell
            print("$displayCell ")
        }
        println()
    }
}

fun main() {
    val playerField = createEmptyField(10)
    playerField[3][2] = '#'
    playerField[3][3] = '#'
    playerField[3][4] = '#'
    playerField[3][5] = '#'

    printField(playerField, "Ваше поле", debug = true)
}
