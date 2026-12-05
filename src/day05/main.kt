package day05

import java.io.File
import kotlin.time.measureTimedValue

sealed interface Button {
    data class Append(val n: Int) : Button
    data class Times(val n: Int) : Button
    data class Divide(val n: Int) : Button
    data class Replace(val from: Char, val to: Char) : Button
    data object Octal : Button
    data object Backspace : Button
}

fun main(args: Array<String>) {
    require(args.size == 1) { "Requires an input file" }

    val (buttons, timeParse) = measureTimedValue {
        File(args[0])
            .readText()
            .split(' ')
            .map { it.trimStart('[').trimEnd(']') }
            .map { text ->
                when {
                    text == "bksp" -> Button.Backspace
                    text == "oct" -> Button.Octal
                    Regex("""\d""").matches(text) -> Button.Append(text[0].digitToInt())
                    Regex("""\*\d""").matches(text) -> Button.Times(text[1].digitToInt())
                    Regex("""/\d""").matches(text) -> Button.Divide(text[1].digitToInt())
                    Regex("""\d->\d""").matches(text) -> Button.Replace(text[0], text[3])
                    else -> error("Invalid button")
                }
            }
    }

    val (answer1, time1) = measureTimedValue { part1(buttons) }
    val (answer2, time2) = measureTimedValue { part2(buttons) }

    println("---")
    println("Parsing: ($timeParse)")
    println("Part 1: $answer1 ($time1)")
    println("Part 2: $answer2 ($time2)")
}

fun part1(buttons: List<Button>): Int {
    val values = mutableSetOf(0)
    val stack = ArrayDeque(listOf(0 to 3)) // 3 Presses left starting at value 0

    while (stack.isNotEmpty()) {
        val (prev, pressesLeft) = stack.removeLast()
        buttons.forEach {
            val next = pressButton(prev, it)
            values.add(next)
            if (pressesLeft > 1) {
                stack.addLast(next to pressesLeft - 1)
            }
        }
    }

    return values.sum()
}

fun part2(buttons: List<Button>): Int {
    val values = mutableSetOf(0)
    val stack = ArrayDeque(listOf(0))

    while (stack.isNotEmpty()) {
        val prev = stack.removeLast()
        buttons.forEach {
            val next = pressButton(prev, it)
            if (next <= 9999 && values.add(next)) {
                stack.addLast(next)
            }
        }
    }

    return values.sum()
}

fun pressButton(prev: Int, button: Button) = when (button) {
    is Button.Append -> prev * 10 + button.n
    is Button.Times -> prev * button.n
    is Button.Divide -> prev / button.n
    is Button.Replace -> prev.toString().replace(button.from, button.to).toInt()
    Button.Octal -> prev.toString(8).toInt()
    Button.Backspace -> prev / 10
}
