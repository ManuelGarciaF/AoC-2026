package day09

import day09.Direction.*
import java.io.File
import kotlin.collections.indices
import kotlin.time.measureTimedValue

typealias Grid = Array<CharArray>

operator fun Grid.get(x: Int, y: Int): Char = this[y][x]
operator fun Grid.get(point: Pair<Int, Int>): Char = this[point.second][point.first]

fun Grid.getOrNull(x: Int, y: Int): Char? = this.getOrNull(y)?.getOrNull(x)
fun Grid.getOrNull(point: Pair<Int, Int>): Char? = this.getOrNull(point.second)?.getOrNull(point.first)


operator fun Grid.set(x: Int, y: Int, value: Char) {
    this[y][x] = value
}

operator fun Grid.set(point: Pair<Int, Int>, value: Char) {
    this[point.second][point.first] = value
}

fun Grid.forEachIndexed(action: (Point) -> Unit) =
    this.indices.forEach { y -> this[y].indices.forEach { x -> action(x to y) } }

fun Grid.sumOfIndexed(action: (Point) -> Long) =
    this.indices.sumOf { y -> this[y].indices.sumOf { x -> action(x to y) } }

fun Grid.deepCopy(): Grid = Array(size) { this[it].copyOf() }

typealias Point = Pair<Int, Int>

enum class Direction(val xOff: Int, val yOff: Int) {
    UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);

    fun shift(point: Point) = point.first + xOff to point.second + yOff

    fun inverse(): Direction = when (this) {
        UP -> DOWN
        DOWN -> UP
        LEFT -> RIGHT
        RIGHT -> LEFT
    }
}

val canConnectTo = mapOf(
    UP to listOf('|', 'F', '7'),
    DOWN to listOf('|', 'L', 'J'),
    LEFT to listOf('-', 'F', 'L'),
    RIGHT to listOf('-', '7', 'J'),
)

val connects = mapOf(
    '|' to setOf(UP, DOWN),
    '-' to setOf(LEFT, RIGHT),
    'F' to setOf(RIGHT, DOWN),
    '7' to setOf(LEFT, DOWN),
    'L' to setOf(RIGHT, UP),
    'J' to setOf(LEFT, UP),
)

fun main(args: Array<String>) {
    require(args.size == 1) { "Requires an input file" }

    val (grid, timeParse) = measureTimedValue {
        File(args[0]).readLines().map(String::toCharArray).toTypedArray()
    }

    val (answer1, time1) = measureTimedValue { part1(grid) }
    val (answer2, time2) = measureTimedValue { part2(grid) }

    println("---")
    println("Parsing: ($timeParse)")
    println("Part 1: $answer1 ($time1)")
    println("Part 2: $answer2 ($time2)")
}

fun part1(grid: Grid) = grid.let(::completeForced)?.let(::cost)

fun part2(grid: Grid) = grid.let(::completeForced)?.let(::fillGrid)?.let(::cost)

val costs = mapOf('|' to 2, '-' to 3, 'F' to 5, '7' to 7, 'L' to 11, 'J' to 13, '.' to 0, '#' to 0)

fun cost(grid: Grid): Long = grid.sumOfIndexed { (x, y) -> costs.getValue(grid[x, y]) * (1L + y + 1000L * x) }

tailrec fun completeForced(grid: Grid): Grid? {
    var changed = false

    for (y in grid.indices) {
        for (x in grid[y].indices) {
            if (grid[x, y] != '.') continue

            val options = validOptions(grid, x to y)

            when (options.size) {
                0 -> return null
                1 -> {
                    grid[x, y] = options.single()
                    changed = true
                }
            }
        }
    }

    return if (changed) completeForced(grid) else grid
}

@Suppress("NON_TAIL_RECURSIVE_CALL")
tailrec fun fillGrid(
    grid: Grid,
    startingPos: Pair<Int, Int> = 0 to 0, // We start at the top-left corner, can always guess it's a 'F'
    currPos: Pair<Int, Int> = 1 to 0, // Start at the first (possibly) unknown value
    prevDirection: Direction = RIGHT // We started at the corner, say we were moving up to force moving rihgt
): Grid? {
    // We filled the grid correctly
    if (currPos == startingPos) return if (grid.any { row -> row.any { it == '.' } }) null else grid

    val currChar = grid[currPos]
    check(currChar != '#') // Sanity check

    if (currChar != '.') { // Just move in the direction of the current piece
        val dir = connects.getValue(currChar).minus(prevDirection.inverse()).singleOrNull() ?: return null

        val nextPos = dir.shift(currPos)
        val nextChar = grid.getOrNull(nextPos) ?: return null

        if (nextChar != '.' && dir.inverse() !in connects.getValue(grid[nextPos])) {
            return null
        }
        return fillGrid(grid, startingPos, nextPos, dir)
    }

    // If we are at a '.', we try all valid options.
    for (option in validOptions(grid, currPos)) {
        val nextGrid = grid.deepCopy()
        nextGrid[currPos] = option
        completeForced(nextGrid) ?: continue // After changing a cell we can force some others.

        val dir = connects.getValue(option).minus(prevDirection.inverse()).single()

        // Return first non null
        return fillGrid(nextGrid, startingPos, dir.shift(currPos), dir) ?: continue
    }

    // None of the alternatives worked.
    return null
}

fun connectableDirections(grid: Grid, pos: Point) =
    Direction.entries
        .filter { dir ->
            grid.getOrNull(dir.shift(pos))?.let { it in (canConnectTo.getValue(dir) + '.') } ?: false
        }
        .toSet()

fun validOptions(grid: Grid, pos: Point): Set<Char> {
    val available = connectableDirections(grid, pos)
    val required = available.filter { grid[it.shift(pos)] != '.' }

    return connects.filterValues { dirs ->
        available.containsAll(dirs) &&
                dirs.containsAll(required)
    }.keys
}
