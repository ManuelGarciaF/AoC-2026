package day03

import java.io.File
import kotlin.math.min

typealias Grid = Array<BooleanArray>

fun main(args: Array<String>) {
    require(args.size == 1) { "Requires an input file" }

    val grid: Grid = File(args[0])
        .readLines()
        .map { line -> line.map { it == '#' }.toBooleanArray() }
        .toTypedArray()

    println("---")
    println("Part 1: ${part1(grid)}")
    println("Part 2: ${part2(grid)}")
}

fun part1(grid: Grid) =
    grid.indices.sumOf { y ->
        val row = grid[y]
        row.indices.sumOf { x ->
            if (!row[x]) 0
            else {
                (1..<min(row.size - x, grid.size - y)).count { i ->
                    row[x + i] && grid[y + i][x] && grid[y + i][x + i]
                }
            }
        }
    }

fun part2(grid: Grid): Int {

    fun inbound(y: Int, x: Int) = y >= 0 && y < grid.size && x >= 0 && x < grid[0].size

    var count = 0
    // Iterate grid
    for (y1 in grid.indices) {
        for (x1 in grid[0].indices) {
            if (!grid[y1][x1]) continue
            // Iterate subrange
            for (dy in 0..<grid.size - y1) {
                for (dx in 1..<grid[y1].size - x1) {
                    // Got a second tree at some offset. A(x1,y1), B(x2,y2), B-A=d(dx,dy)
                    // Rotation by 90deg is (x,y)->(y,-x). Check the other two points.
                    val x2 = x1 + dx
                    val y2 = y1 + dy
                    val x3 = x2 + dy
                    val y3 = y2 - dx
                    val x4 = x3 - dx
                    val y4 = y3 - dy
                    if (grid[y2][x2] && inbound(y3, x3) && inbound(y4, x4) && grid[y3][x3] && grid[y4][x4]) {
                        count++
                    }
                }

            }

        }
    }
    return count
}

