package day03

import java.io.File
import kotlin.math.min
import kotlin.time.measureTimedValue

typealias Grid = Array<BooleanArray>

private operator fun Grid.get(x: Int, y: Int): Boolean = this[y][x]

fun main(args: Array<String>) {
    require(args.size == 1) { "Requires an input file" }

    val (grid: Grid, timeParse) = measureTimedValue {
        File(args[0])
            .readLines()
            .map { line -> line.map { it == '#' }.toBooleanArray() }
            .toTypedArray()
    }

    val (answer1, time1) = measureTimedValue { part1(grid) }
    val (answer2, time2) = measureTimedValue { part2(grid) }

    println("---")
    println("Parsing ($timeParse)")
    println("Part 1: $answer1 ($time1)")
    println("Part 2: $answer2 ($time2)")
}

fun part1(grid: Grid) =
    grid.indices.sumOf { y ->
        val row = grid[y]
        row.indices.sumOf { x ->
            if (!row[x]) 0
            else (1..<min(row.size - x, grid.size - y)).count { i ->
                row[x + i] && grid[x, y + i] && grid[x + i, y + i]
            }
        }
    }

fun part2(grid: Grid): Int {

    fun hasTree(x: Int, y: Int) = y >= 0 && y < grid.size && x >= 0 && x < grid[0].size && grid[x, y]

    var count = 0
    // Iterate grid
    for (y1 in grid.indices) {
        for (x1 in grid[0].indices) {

            // Find first tree
            if (!grid[x1, y1]) continue

            // Iterate subrange
            for (dy in 0..<grid.size - y1) {
                for (dx in 1..<grid[y1].size - x1) {
                    // Got a second tree at some offset d: A(x1,y1), B(x2,y2), B-A=d(dx,dy)
                    // Rotation by 90deg is (x,y)->(y,-x). Check all other three corners
                    val x2 = x1 + dx
                    val y2 = y1 + dy

                    val x3 = x2 + dy
                    val y3 = y2 - dx

                    val x4 = x3 - dx
                    val y4 = y3 - dy

                    if (hasTree(x2, y2) && hasTree(x3, y3) && hasTree(x4, y4)) {
                        count++
                    }
                }

            }

        }
    }
    return count
}