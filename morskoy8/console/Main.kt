package console

import ai.RandomAI
import ai.Shooter
import ai.SmartAI
import engine.BattleModel
import model.*

private fun resultText(result: ShotResult): String = when (result) {
    ShotResult.Miss -> "Промах"
    ShotResult.Hit -> "Ранен"
    is ShotResult.Sunk -> "Убит (палуб: ${result.cells.size})"
    ShotResult.AlreadyShot -> "Сюда уже стреляли"
    ShotResult.OutOfBounds -> "Клетка вне поля"
}

// Возвращает null, если игрок ввёл quit.
private fun askCell(): Cell? {
    while (true) {
        print("Ваш выстрел (строка столбец): ")
        val text = readlnOrNull()?.trim()?.lowercase() ?: return null
        if (text == "quit") return null
        val parts = text.split(Regex("\\s+"))
        val row = parts.getOrNull(0)?.toIntOrNull()
        val col = parts.getOrNull(1)?.toIntOrNull()
        if (parts.size == 2 && row != null && col != null) return Cell(row, col)
        println("Введите два целых числа.")
    }
}

// Игрок отвечает м/р/у, ответ сверяется с его полем. null — выход.
private fun reportFromHuman(actual: ShotResult): ShotResult? {
    val expected = when (actual) {
        ShotResult.Miss -> "м"
        ShotResult.Hit -> "р"
        is ShotResult.Sunk -> "у"
        ShotResult.AlreadyShot, ShotResult.OutOfBounds -> return actual
    }
    while (true) {
        print("Ваш ответ: м — мимо, р — ранен, у — убит: ")
        val answer = readlnOrNull()?.trim()?.lowercase() ?: return null
        if (answer == "quit") return null
        if (answer == expected) return actual
        println("Ответ не совпадает с вашим полем. Проверьте и повторите.")
    }
}

private fun chooseOpponent(): Shooter {
    while (true) {
        println("Выберите противника: 1 — случайный, 2 — умный")
        when (readlnOrNull()?.trim()) {
            "1" -> return RandomAI()
            "2", null -> return SmartAI()
            else -> println("Введите 1 или 2.")
        }
    }
}

private fun askYes(question: String): Boolean {
    println("$question (y/n)")
    return readlnOrNull()?.trim()?.lowercase() == "y"
}

// Одна партия. Возвращает false, если игрок вышел.
private fun playGame(human: Player, computer: Player, ai: Shooter, debug: Boolean): Boolean {
    if (!placePlayerShips(human)) return false
    placeEnemyShips(computer)

    val battle = BattleModel(human, computer)
    var showFields = true
    var moves = 0
    var sunkByComputer = 0

    while (!battle.isFinished) {
        if (showFields) printBothFields(human, computer)
        showFields = true

        if (battle.humanTurn) {
            val cell = askCell() ?: return false
            val result = battle.fire(cell)
            println(resultText(result))
            if (result == ShotResult.AlreadyShot || result == ShotResult.OutOfBounds) {
                showFields = false
                continue
            }
            moves++
        } else {
            val cell = ai.chooseShot() ?: error("Нет доступных клеток для выстрела")
            println("Компьютер стреляет в ${cell.row} ${cell.col}")
            val reported = reportFromHuman(battle.fire(cell)) ?: return false
            ai.onShotResult(cell, reported)
            moves++
            println("Компьютер: ${resultText(reported)}")
            if (debug) println("[ИИ] ${ai.diagnostics()}")
            if (reported is ShotResult.Sunk) sunkByComputer++
        }
    }

    printBothFields(human, computer)
    println(if (human.hasShips()) "Вы победили!" else "Победил компьютер!")
    println("Игра длилась ходов: $moves")
    println("Компьютер потопил кораблей: $sunkByComputer")
    println(human.status())
    println(computer.status())
    return true
}

fun main() {
    runTests()
    printRules()

    val human = Player("Вы")
    val computer = Player("Компьютер")
    do {
        human.reset()
        computer.reset()
        val ai = chooseOpponent()
        val debug = askYes("Включить диагностику ИИ?")
        if (!playGame(human, computer, ai, debug)) {
            println("Вы вышли из игры.")
            break
        }
    } while (askYes("Сыграть ещё раз?"))
}
