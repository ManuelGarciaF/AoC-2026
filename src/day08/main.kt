package day08

import java.io.File
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sqrt
import kotlin.time.measureTimedValue

data class Input(val seed: String, val startIndex: Long, val length: Long)

fun main(args: Array<String>) {
    require(args.size == 1) { "Requires an input file" }

    val (input, timeParse) = measureTimedValue {
        File(args[0])
            .readLines()
            .map { it.split(": ").last() }
            .let { Input(it[0], it[1].toLong() - 1L, it[2].toLong()) }
    }

    val (answer1, time1) = measureTimedValue { input.solveNaive() }
    val (answer2, time2) = measureTimedValue { input.copy(startIndex = input.startIndex + 100000000000000).solveRecursive() }

    println("---")
    println("Parsing: ($timeParse)")
    println("Part 1: $answer1 ($time1)")
    println("Part 2: $answer2 ($time2)")
}

// Naive implementation, we build the string. Amount of iterations can be precalculated from the fact that the resulting
// string's length is the seed length + the sum of the first N integers, with N being the number of iterations.
fun Input.solveNaive() =
    (1..(sqrt(2.0 * (startIndex + length - seed.length) + 0.25)).roundToInt())
        .fold(seed) { str, n -> str + str.substring(n - 1, n - 1 + n).reversed() }
        .substring((startIndex).toInt(), (startIndex + length).toInt())

// We can trace the indexes back to get the chars without building the string.
fun Input.solveRecursive() = (startIndex..<(startIndex + length)).map { getAt(it) }.joinToString("")

fun Input.getAt(i: Long): Char = if (i < seed.length) seed[i.toInt()] else getAt(sourceIndex(i))

// What index is this character copied from
fun Input.sourceIndex(i: Long): Long {
    val n = iter(i)
    val offset = i - iterStart(n)
    val endOfIter = 2 * n - 2
    return endOfIter - offset // Reverses, so end-offset
}

// For an index, what iteration generates it. Uses the same formula as naive solution
fun Input.iter(i: Long): Long = if (i < seed.length) 0 else sqrt(2.0 * (i - seed.length) + 0.25).roundToLong()

// Index where iteration n starts
fun Input.iterStart(n: Long): Long = if (n == 0L) 0L else seed.length + n * (n - 1) / 2
