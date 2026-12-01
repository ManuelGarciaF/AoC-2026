package day01

import java.io.File

fun main(args: Array<String>) {
    require(args.size == 1) { "Requires an input file" }

    val path = args[0]
    println("Part 1: ${solve(path, mostFrequent = true)}")
    println("Part 2: ${solve(path, mostFrequent = false)}")
}

fun solve(path: String, mostFrequent: Boolean) =
    File(path).useLines { lines ->
        lines.map(String::toInt).groupingBy { it }.eachCount()
    }
        .entries
        .sortedBy { if (mostFrequent) -it.value else it.value }
        .take(3)
        .map { it.key }
        .reduce(Int::times)