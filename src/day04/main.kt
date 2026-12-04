package day04

import java.io.File
import kotlin.time.measureTimedValue

enum class Instruction {
    R, O, Y, G, B, V
}

fun main(args: Array<String>) {
    require(args.size == 1) { "Requires an input file" }

    val (barcodes, timeParse) = measureTimedValue {
        File(args[0]).readLines().map { line ->
            line.map {
                when (it) {
                    'r', 'o', 'y', 'g', 'b', 'v' -> Instruction.valueOf(it.uppercase())
                    '?' -> null
                    else -> error("Invalid instruction")
                }
            }
        }
    }

    val (answer1, time1) = measureTimedValue { part1(barcodes) }
    val (answer2, time2) = measureTimedValue { part2(barcodes) }

    println("---")
    println("Parsing: ($timeParse)")
    println("Part 1: $answer1 ($time1)")
    println("Part 2: $answer2 ($time2)")
}

fun part1(barcodes: List<List<Instruction?>>) = barcodes.sumOf(::shortestSeq)

fun part2(barcode: List<List<Instruction?>>) = shortestSeq(barcode.flatten())

// Check if all the elements in a column formed by splitting the input in chunks of increasing length are equal (excluding ?).
fun shortestSeq(barcode: List<Instruction?>) =
    (1..barcode.size).first { len ->
        // Column indexes of a given size.
        (0..<len).all { column ->
            // Build the column from the offsets and check if it has only one valid symbol.
            (column..<barcode.size step len).map(barcode::get).distinct().filterNotNull().size <= 1
        }
    }
