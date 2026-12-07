fun printBothFields(player: Player, enemy: Player) {
    println("=== Поле игрока ${player.name} ===       === Поле игрока ${enemy.name} ===")
    print("   ")
    for (l in 0..1) {
        for (c in 0..9) print("$c ")
        print("           ")
    }
    println()

    for (r in 0..9) {
        
        print("$r  ")
        for (c in 0..9) print("${player.field[r][c]} ")

        print("        ")
        print("$r  ")

        for (c in 0..9) print("${enemy.field[r][c]} ")
        println()
    }
}

fun main() {
    val player = Player()
    val enemy = Player()

    print("Введите имя первого игрока: ")
    player.name = readln()

    print("Введите имя второго игрока: ")
    enemy.name = readln()

    player.shots = 32
    player.hits = 8
    player.shipLeft = 9
    player.isMyTurn = true

    player.makeShot(3, 2)
    player.makeShot(5, 7)

    println()
    player.whereDidIShoot()
    enemy.whereDidIShoot()

    player.printStats()
    player.isItMyTurnNow()

    println()
    printBothFields(player, enemy)
}
