package day06

import java.io.File
import kotlin.time.measureTimedValue

fun main(args: Array<String>) {
    require(args.size == 1) { "Requires an input file" }

    val (neighbors, timeParse) = measureTimedValue {
        File(args[0]).readLines().associate { line ->
            line.split('-', limit = 2).let { (id, connections) ->
                id.toInt() to connections.split(',').map(String::toInt)
            }
        }
    }

    val (answer1, time1) = measureTimedValue { part1(neighbors) }
    val (answer2, time2) = measureTimedValue { part2(neighbors) }

    println("---")
    println("Parsing: ($timeParse)")
    println("Part 1: $answer1 ($time1)")
    println("Part 2: $answer2 ($time2)")
}

fun buildGraph(lights: Map<Int, List<Int>>): Map<Int, Set<Int>> {
    val grid = mutableMapOf<Int, MutableSet<Int>>()
    lights.forEach { (id, connections) ->
        val connSet = grid.getOrPut(id) { mutableSetOf() }
        connections.forEach {
            connSet.add(it)
            grid.getOrPut(it) { mutableSetOf() }.add(id)
        }
    }
    return grid
}

fun part1(lights: Map<Int, List<Int>>): Int {

    val graph = buildGraph(lights)

    // Center has the largest min cost from every edge.
    val minCosts = mutableMapOf<Int, Int>()
    val edges = graph.filterValues { it.size == 3 }.keys
    edges.forEach { minCosts[it] = 0 }

    val queue = ArrayDeque(edges)
    while (queue.isNotEmpty()) {
        val node = queue.removeFirst()
        graph
            .getValue(node)
            .filterNot(minCosts::contains)
            .forEach { neighbor ->
                minCosts[neighbor] = minCosts.getValue(node) + 1
                queue.addLast(neighbor)
            }
    }

    return minCosts.maxBy { it.value }.key
}

fun part2(lights: Map<Int, List<Int>>): String {

    val grid = buildGraph(lights)
    val untangled = mutableListOf(mutableListOf<Int>())
    val visited = mutableSetOf<Int>()

    fun unvisitedNeighbors(node: Int) = grid.getValue(node).filterNot(visited::contains)

    // Build first row
    val startNode = grid.entries.first { it.value.size == 2 }.key
    var currNode = startNode
    while (true) {
        untangled.last().add(currNode)
        visited.add(currNode)

        // Stop if we reached the other corner
        if (currNode != startNode && grid.getValue(currNode).size == 2) break

        currNode = unvisitedNeighbors(currNode).first { grid.getValue(it).size < 4 }
    }

    // Build next row by adding all the unvisited neighbors from the previous row
    while (unvisitedNeighbors(untangled.last().first()).isNotEmpty()) {
        val nextRow = untangled.last().map { unvisitedNeighbors(it).single() }
        visited.addAll(nextRow)
        untangled.add(nextRow.toMutableList())
    }

    fun coords(id: Int): Pair<Int, Int> {
        val y = untangled.indexOfFirst { it.contains(id) }
        val x = untangled[y].indexOf(id)
        return x to y
    }

    // Used desmos to figure out I needed to flip the grid by y = -x.
    // Could also programatically try all symmetries until the correct one is found,
    // but that's too annoying.
    val points = listOf(coords(1), coords(2), coords(3), coords(2026))

    val flipped = points.map { (x, y) -> -y to -x }
    val dx = 47 - flipped[0].first
    val dy = 30 - flipped[0].second
    val final = flipped.map { (x, y) -> (x + dx) to (y + dy) }

    check(final[0] == 47 to 30)
    check(final[1] == 29 to 59)
    check(final[2] == 56 to 35)

    return "${final[3].first},${final[3].second}"
}