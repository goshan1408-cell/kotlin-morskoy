// Точка входа и игровой цикл.

fun isGameOver(player: Player, enemy: Player): Boolean =
    !player.hasShips() || !enemy.hasShips()

// Одна партия. Возвращает false, если игрок вышел через quit.
fun playGame(player: Player, enemy: Player, ai: EnemyAI): Boolean {
    println("\n=== РАССТАНОВКА ВАШИХ КОРАБЛЕЙ ===")
    if (!placePlayerShips(player)) return false
    placeEnemyShips(enemy)

    println("\n=== ИГРА НАЧАЛАСЬ ===  (для выхода введите quit)")
    var playerTurn = true
    var moves = 0
    var showFields = true

    while (!isGameOver(player, enemy)) {
        if (playerTurn) {
            if (showFields) {
                printBothFields(player, enemy)
                printStatus(player, enemy)
            }
            println("Ваш ход (строка столбец):")
            val (r, c) = readCoordinate() ?: return false
            if (!enemy.canShootAt(r, c)) {
                println("Вы уже стреляли в эту клетку! Выберите другую.")
                showFields = false
                continue
            }
            showFields = true
            moves++
            if (enemy.shoot(r, c)) {
                println("Попадание!")
            } else {
                println("Промах.")
                playerTurn = false
            }
        } else {
            val (r, c) = ai.chooseShot()
            val hit = player.shoot(r, c)
            ai.onShotResult(r, c, hit)
            moves++
            if (hit) {
                println("Компьютер попал в ($r, $c)!")
            } else {
                println("Компьютер промахнулся в ($r, $c).")
                playerTurn = true
            }
        }
    }

    printBothFields(player, enemy)
    println(if (enemy.hasShips()) "Победил компьютер!" else "Вы победили!")
    printResult(moves, player, enemy, ai)
    return true
}

fun main() {
    val player = Player("Вы")
    val enemy = Player("Компьютер")
    val ai = EnemyAI(player)

    printRules()
    do {
        player.reset()
        enemy.reset()
        ai.reset()
        ai.difficulty = readDifficulty()

        if (!playGame(player, enemy, ai)) {
            println("Вы вышли из игры.")
            break
        }
        println("Сыграть ещё раз? (y/n)")
    } while (readln().trim().lowercase() == "y")
}
