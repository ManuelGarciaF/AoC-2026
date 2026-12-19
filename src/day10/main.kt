package day10

import java.io.File
import java.util.PriorityQueue
import kotlin.collections.buildList
import kotlin.time.measureTimedValue

typealias Grid = Array<CharArray>

operator fun Grid.get(pos: Point) = this[pos.second][pos.first]

enum class Direction(val xOff: Int, val yOff: Int) {
    UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);
}

typealias Point = Pair<Int, Int>

fun Point.move(dir: Direction): Point = first + dir.xOff to second + dir.yOff

fun main(args: Array<String>) {
    require(args.size == 1) { "Requires an input file" }

    val (grids, timeParse) = measureTimedValue {
        buildList {
            add(mutableListOf<CharArray>())
            File(args[0]).forEachLine {
                if (it.isEmpty()) add(mutableListOf()) else last().add(it.toCharArray())
            }
        }.map { it.toTypedArray() }
    }

    println("---")
    println("Parsing: ($timeParse)")

    val (answer1, time1) = measureTimedValue { part1(grids) }
    println("Part 1: $answer1 ($time1)")

    val (answer2, time2) = measureTimedValue { part2(grids) }
    println("Part 2: $answer2 ($time2)")
}

// Shortest path for each robot
fun part1(grids: List<Grid>) =
    grids.map { grid ->
        grid.findAll('@').sumOf { shortestPath(grid, it) }.toLong()
    }.reduce(Long::times)

fun part2(grids: List<Grid>) = grids.map { shortestGroupPath(it).toLong() }.reduce(Long::times)

fun Grid.findAll(char: Char): List<Point> =
    flatMapIndexed { y, row -> row.indices.filter { row[it] == char }.map { it to y } }

data class Node(val pos: Point, val moves: Int)

fun shortestPath(grid: Grid, startPos: Point): Int {
    val queue = ArrayDeque<Node>()
    val visited = mutableSetOf(startPos)
    queue.add(Node(startPos, 0))

    while (queue.isNotEmpty()) {
        val (pos, moves) = queue.removeFirst()
        visited.add(pos)

        when (grid[pos]) {
            'S' -> return moves
            '#' -> continue
            else -> queue.addAll(
                Direction.entries.map { pos.move(it) }
                    .filter { it !in visited }
                    .map { Node(it, moves + 1) }
            )
        }
    }

    error("No valid path")
}

data class GroupNode(val positions: List<Point>, val moves: Int, val score: Int)

fun shortestGroupPath(grid: Grid): Int {
    val robots = grid.findAll('@')

    // Grade each cell on how far it is from the shelter.
    val distances = buildDistances(grid)

    val pq = PriorityQueue(compareBy(GroupNode::score))
    val bestMoves = mutableMapOf(robots to 0)
    pq.add(GroupNode(robots, 0, 0))

    while (true) {
        val (positions, moves) = pq.poll() ?: break

        if (positions.all { grid[it] == 'S' }) return moves

        val nextPositions = Direction.entries.map { dir ->
            positions.map { pos ->
                val next = pos.move(dir)
                if (grid[next] == '#') pos else next
            }
        }.filter { it !in bestMoves || bestMoves.getValue(it) > moves + 1 }

        pq.addAll(nextPositions.map { positions ->
            GroupNode(
                positions,
                moves + 1,
                moves + 1 + positions.maxOf { distances.getValue(it) },
            )
        })
        bestMoves.putAll(nextPositions.map { it to moves + 1 })
    }

    error("No path found")
}

fun buildDistances(grid: Grid): Map<Point, Int> {
    val heur = mutableMapOf<Point, Int>()
    val goals = grid.findAll('S')

    val scoringQueue = ArrayDeque(goals.map { it to 0 })
    while (scoringQueue.isNotEmpty()) {
        val (pos, score) = scoringQueue.removeFirst()
        heur[pos] = score

        scoringQueue.addAll(
            Direction.entries
                .map { pos.move(it) }
                .filter { (grid[it] == '.' || grid[it] == '@') && it !in heur }
                .map { it to score + 1 }
        )
    }

    return heur
}