package day11

import day11.Instruction.*
import java.io.File
import kotlin.collections.map
import kotlin.time.measureTimedValue

fun main(args: Array<String>) {
    require(args.size == 1) { "Requires an input file" }

    val (instructions, timeParse) = measureTimedValue {
        File(args[0]).readLines().map { it.removePrefix("acc = ").split(" ").let(::parseInstruction) }
    }

    println("---")
    println("Parsing: ($timeParse)")

    val (answer1, time1) = measureTimedValue { instructions.run(2026L) }
    println("Part 1: $answer1 ($time1)")

    val (answer2, time2) = measureTimedValue { instructions.inputs(2026L) }
    println("Part 2: $answer2 ($time2)")
}

sealed interface Instruction {
    data class Add(val n: Long) : Instruction
    data class Sub(val n: Long) : Instruction
    data class IfGT(val n: Long, val ins: Instruction) : Instruction
    data class IfLT(val n: Long, val ins: Instruction) : Instruction
}

fun parseInstruction(tokens: List<String>): Instruction = when {
    tokens.size >= 7 && tokens[3] == "if" && tokens[5] == ">" -> IfGT(
        tokens[6].toLong(),
        parseInstruction(tokens.subList(0, 3))
    )

    tokens.size >= 7 && tokens[3] == "if" && tokens[5] == "<" -> IfLT(
        tokens[6].toLong(),
        parseInstruction(tokens.subList(0, 3))
    )

    tokens[1] == "+" -> Add(tokens[2].toLong())
    tokens[1] == "-" -> Sub(tokens[0].toLong())
    else -> error("Invalid instruction: $tokens")
}

fun List<Instruction>.run(initial: Long): Long = fold(initial) { acc, ins -> ins.run(acc) }

fun Instruction.run(acc: Long): Long = when (this) {
    is Add -> acc + n
    is Sub -> n - acc
    is IfGT -> if (acc > n) ins.run(acc) else acc
    is IfLT -> if (acc < n) ins.run(acc) else acc
}

fun List<Instruction>.inputs(final: Long): Long =
    reversed()
        .fold(listOf(final..final)) { values, ins ->
            values.flatMap { ins.inverse(it) }.merge()
        }
        .sumOf { it.last - it.first + 1 }

fun Instruction.inverse(r: LongRange): List<LongRange> = when (this) {
    is Add -> listOf(r.shift(-n))
    is Sub -> listOf(r.reflect(n))

    // x <= n skipped, x=result
    // x > n run, x=ins.inverse(result)
    is IfGT -> setOf(
        r.clip(Long.MIN_VALUE..n),
        ins.inverse(r).single().clip(n + 1..Long.MAX_VALUE)
    ).filterNot { it.isEmpty() }

    // x >= n skipped, x=result
    // x < n run, x=ins.inverse(result)
    is IfLT -> setOf(
        r.clip(n..Long.MAX_VALUE),
        ins.inverse(r).single().clip(Long.MIN_VALUE..<n)
    ).filterNot { it.isEmpty() }
}

fun LongRange.shift(n: Long): LongRange = first + n..last + n
fun LongRange.reflect(n: Long): LongRange = n - last..n - first
fun LongRange.clip(other: LongRange): LongRange = maxOf(first, other.first)..minOf(last, other.last)

fun List<LongRange>.merge(): List<LongRange> = sortedBy { it.first }.fold(mutableListOf()) { acc, curr ->
    val prev = acc.lastOrNull()
    if (prev != null && prev.last + 1 >= curr.first) {
        acc[acc.lastIndex] = prev.first..maxOf(prev.last, curr.last)
    } else {
        acc.add(curr)
    }
    acc
}