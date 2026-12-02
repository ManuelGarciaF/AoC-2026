package day02

import java.io.File

fun main(args: Array<String>) {
    require(args.size == 1) { "Requires an input file" }

    val colors = File(args[0]).readText().map {
        when (it) {
            'r' -> 0
            'o' -> 1
            'y' -> 2
            'g' -> 3
            'b' -> 4
            'v' -> 5
            else -> error("Invalid instruction")
        }
    }

    println("Part 1: ${part1(colors)}")
    println("Part 2: ${part2(colors)}")
}

fun off(pos: Int, color: Int) = (color - pos + 1).mod(6) + 1

fun part1(colors: List<Int>) = colors.fold(0) { pos, color -> pos + off(pos, color) }

// Best choice always is to repeat the same color. When done with color switch to next best.
fun part2(colors: List<Int>): Int {
    val counts = colors.groupingBy { it }.eachCount().toMutableMap()

    var pos = 0
    while (counts.isNotEmpty()) {
        val (color, count) = counts.maxBy { off(pos, it.key) }
        pos += off(pos, color) + (count - 1) * 6
        counts.remove(color)
    }

    return pos
}
