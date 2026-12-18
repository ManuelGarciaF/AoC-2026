package day09

import day09.Direction.UP
import day09.Direction.DOWN
import day09.Direction.LEFT
import day09.Direction.RIGHT
import java.io.File
import kotlin.collections.indices
import kotlin.time.measureTimedValue

tailrec fun <T> fixedPoint(value: T, transform: (T) -> T): T {
    val next = transform(value)
    return if (next == value) next else fixedPoint(next, transform)
}

typealias RawGrid = Array<CharArray>

typealias Grid = List<List<Set<Piece>>>

operator fun Grid.get(pos: Point): Set<Piece> =
    this[pos.second][pos.first]

fun Grid.getOrNull(pos: Point): Set<Piece>? =
    getOrNull(pos.second)?.getOrNull(pos.first)

enum class Direction(val xOff: Int, val yOff: Int) {
    UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);

    fun inverse(): Direction = when (this) {
        UP -> DOWN
        DOWN -> UP
        LEFT -> RIGHT
        RIGHT -> LEFT
    }
}

typealias Point = Pair<Int, Int>

fun Point.move(dir: Direction): Point = first + dir.xOff to second + dir.yOff

typealias Piece = Char

val pieceConnections = mapOf(
    '|' to setOf(UP, DOWN),
    '-' to setOf(LEFT, RIGHT),
    'F' to setOf(RIGHT, DOWN),
    '7' to setOf(LEFT, DOWN),
    'L' to setOf(RIGHT, UP),
    'J' to setOf(LEFT, UP),
    '#' to emptySet(),
)

val Piece.connections get() = pieceConnections.getValue(this)

val Set<Piece>.forcedConnections
    get() = map { it.connections }
        .reduceOrNull { a, b -> a intersect b }
        ?: emptySet()

fun main(args: Array<String>) {
    require(args.size == 1) { "Requires an input file" }

    val (grid, timeParse) = measureTimedValue {
        File(args[0]).readLines().map(String::toCharArray).toTypedArray()
    }

    println("---")
    println("Parsing: ($timeParse)")

    val (answer1, time1) = measureTimedValue { part1(grid) }
    println("Part 1: $answer1 ($time1)")

    val (answer2, time2) = measureTimedValue { part2(grid) }
    println("Part 2: $answer2 ($time2)")
}

fun part1(rawGrid: RawGrid) = fixedPoint(rawGrid.toGrid(), ::enforceNeighborConstraints)
    .let(::cost)

fun part2(rawGrid: RawGrid): Long {
    val traceCount = rawGrid.sumOf { row -> row.count { it != '#' } }

    fun collapse(grid: Grid) = fixedPoint(grid) {
        preventSmallLoops(enforceNeighborConstraints(it), traceCount)
    }

    return backtrackFill(collapse(rawGrid.toGrid()), collapseFunction = ::collapse, traceCount = traceCount)!!
        .let(::cost)
}

fun RawGrid.toGrid(): Grid = this.map { row ->
    row.map {
        when (it) {
            '.' -> setOf('|', '-', 'F', '7', 'L', 'J')
            else -> setOf(it)
        }
    }
}

// Do something like wave function collapse, each cell contains the possible values and gets we restrict them
fun enforceNeighborConstraints(grid: Grid): Grid =
    grid.mapIndexed { y, row ->
        row.mapIndexed { x, cellPossibilities ->
            // Check if there are any restrictions given the neighbors
            val neighbors = Direction.entries.mapNotNull { dir ->
                grid.getOrNull((x to y).move(dir))?.let { dir to it }
            }.toMap()
            val mustConnectTo = neighbors.filter { (dir, neighPossibilities) ->
                neighPossibilities.all { dir.inverse() in it.connections }
            }.keys
            val mustNotConnectTo = Direction.entries.filter { dir ->
                dir !in neighbors || neighbors.getValue(dir).none { dir.inverse() in it.connections }
            }.toSet()

            cellPossibilities.filter { possibility ->
                val dirs = possibility.connections
                dirs.containsAll(mustConnectTo) && dirs.none(mustNotConnectTo::contains)
            }.toSet()
        }
    }

fun preventSmallLoops(grid: Grid, maxLoopSize: Int): Grid {
    val forced = grid.map { row -> row.map { it.forcedConnections } }

    fun isForced(x: Int, y: Int, dir: Direction): Boolean = dir in forced[y][x] &&
            forced.getOrNull(y + dir.yOff)?.getOrNull(x + dir.xOff)?.contains(dir.inverse()) == true

    // Assign a path number to each cell
    val paths = Array(grid.size) { IntArray(grid[it].size) { -1 } }
    val sizes = mutableListOf<Int>()

    // Flood fill
    for (y in grid.indices) {
        for (x in grid[y].indices) {
            if (paths[y][x] != -1) continue

            val id = sizes.size
            var size = 0
            val queue = ArrayDeque(listOf(x to y))
            paths[y][x] = id

            while (queue.isNotEmpty()) {
                val (currX, currY) = queue.removeFirst()
                size++

                // Move to all forced directions.
                for (dir in Direction.entries) {
                    if (!isForced(currX, currY, dir)) continue

                    val nextX = currX + dir.xOff
                    val nextY = currY + dir.yOff

                    // Check next cell isn't already painted.
                    if (paths[nextY][nextX] != -1) continue
                    paths[nextY][nextX] = id
                    queue.addLast(nextX to nextY)
                }
            }

            sizes.add(size)
        }
    }

    return grid.mapIndexed { y, row ->
        row.mapIndexed { x, possibilities ->
            val id = paths[y][x]

            if (possibilities.size <= 1 || sizes[id] == maxLoopSize)
                possibilities
            else {
                // Remove all directions that would form a smaller loop.
                val forbidden = Direction.entries.filter { dir ->
                    !isForced(x, y, dir) &&
                            paths.getOrNull(y + dir.yOff)
                                ?.getOrNull(x + dir.xOff) == id
                }

                possibilities.filter { piece ->
                    piece.connections.none(forbidden::contains)
                }.toSet()
            }
        }
    }
}

tailrec fun loopSize(
    grid: Grid,
    pos: Pair<Int, Int>,
    dir: Direction,
    endDir: Direction,
    count: Int = 1,
    startPos: Pair<Int, Int> = pos,
): Int? {
    val nextPos = pos.move(dir)

    if (nextPos == startPos) return if (dir == endDir) count else null

    // If path is not collapsed there is no loop yet.
    val nextPiece = grid[nextPos.second][nextPos.first].singleOrNull() ?: return null

    // If nextPiece has > 1 valid connections it does not connect with us, invalid loop. If it's '#', it has 0, also invalid.
    val nextDirection = nextPiece.connections.minus(dir.inverse()).singleOrNull() ?: return null

    // Completed the loop
    return loopSize(grid, nextPos, nextDirection, endDir, count + 1, startPos)
}

fun Grid.withPiece(x: Int, y: Int, piece: Piece): Grid =
    toMutableList().apply {
        this[y] = this[y].toMutableList().apply {
            this[x] = setOf(piece)
        }
    }

tailrec fun backtrackFill(
    grid: Grid,
    pos: Pair<Int, Int> = 0 to 0, // We can just start at the top-left corner. We'll end when we get back here moving UP.
    dir: Direction = RIGHT,
    collapseFunction: (Grid) -> Grid,
    traceCount: Int,
): Grid? {
    val nextPos = pos.move(dir)

    // We got back to the start, check if it's all filled.
    if (nextPos == 0 to 0 && dir == UP) return grid.takeIf { loopSize(it, 0 to 0, RIGHT, UP) == traceCount }

    val nextPieces = grid[nextPos.second][nextPos.first]

    // If collapsed, just move there.
    if (nextPieces.size == 1) {
        val nextDirection = nextPieces.first().connections.minus(dir.inverse()).singleOrNull() ?: return null
        return backtrackFill(grid, nextPos, nextDirection, collapseFunction, traceCount)
    }

    // Try all variants, collapsing after assigning.
    for (piece in nextPieces) {
        val nextDirection = piece.connections.minus(dir.inverse()).singleOrNull() ?: continue
        val newGrid = collapseFunction(grid.withPiece(nextPos.first, nextPos.second, piece))

        if (newGrid.any { row -> row.any { it.isEmpty() } }) continue // Reject invalid boards

        @Suppress("NON_TAIL_RECURSIVE_CALL")
        return backtrackFill(newGrid, nextPos, nextDirection, collapseFunction, traceCount) ?: continue
    }

    // No alternative worked.
    return null
}

val costs = mapOf('|' to 2, '-' to 3, 'F' to 5, '7' to 7, 'L' to 11, 'J' to 13, '.' to 0, '#' to 0)

fun cost(grid: Grid): Long = grid.indices.sumOf { y ->
    grid[y].indices.sumOf { x ->
        val char = grid[y][x].singleOrNull() ?: return@sumOf 0
        costs.getValue(char) * (1L + y + 1000L * x)
    }
}