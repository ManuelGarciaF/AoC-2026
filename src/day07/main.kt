package day07

import java.io.File
import kotlin.time.measureTimedValue
import com.microsoft.z3.*

sealed interface Location {
    data class Absolute(val x: Int, val y: Int) : Location
    data class Relative(val base: String, val x: Int, val y: Int) : Location
    data class Between(val a: String, val b: String) : Location
}

fun main(args: Array<String>) {
    require(args.size == 1) { "Requires an input file" }

    val (locations, timeParse) = measureTimedValue {
        File(args[0])
            .readLines()
            .map { line ->
                val parts = line.split(' ')
                parts[0] to when (parts[2]) {
                    "at" -> parts[3].split(',', limit = 2)
                        .let { (x, y) -> Location.Absolute(x.toInt(), y.toInt()) }

                    "between" -> Location.Between(parts[3], parts[5])

                    else -> parts[2].split(',', limit = 2)
                        .let { (x, y) -> Location.Relative(parts[4], x.toInt(), y.toInt()) }
                }
            }
            .groupBy({ it.first }, { it.second })
    }


    val (answers, timeSolve) = measureTimedValue { solve(locations) }

    println("---")
    println("Parsing: ($timeParse)")
    println("Solutions: $answers ($timeSolve)")
}

fun solve(locations: Map<String, List<Location>>) = locate(locations)
    .let { (s, x) -> "SHOVEL: ${s.first.toInt()},${s.second.toInt()} ; X: ${x.first.toInt()},${x.second.toInt()}" }

// I wanted a nice simple recursive solution, but I guess let's just throw the problem into z3.
fun locate(ls: Map<String, List<Location>>) = Context().use { ctx ->
    val solver = ctx.mkSolver()

    fun variable(name: String, axis: String) = ctx.mkRealConst("$axis$name")
    val two = ctx.mkReal(2)

    ls.forEach { (name, locations) ->
        locations.forEach { l ->
            listOf("x", "y").forEach { axis ->
                val v = variable(name, axis)
                solver.add(
                    when (l) {
                        is Location.Absolute -> ctx.mkEq(
                            v,
                            ctx.mkReal(if (axis == "x") l.x else l.y)
                        )

                        is Location.Relative -> ctx.mkEq(
                            v,
                            ctx.mkAdd(
                                ctx.mkReal(if (axis == "x") l.x else l.y),
                                variable(l.base, axis)
                            )
                        )

                        is Location.Between -> ctx.mkEq(
                            ctx.mkMul(v, two),
                            ctx.mkAdd(variable(l.a, axis), variable(l.b, axis)),
                        )
                    }
                )
            }
        }
    }

    if (solver.check() != Status.SATISFIABLE) error("Problem not solvable")

    val model = solver.model

    fun getVariable(id: String, axis: String): Double {
        val v = model.eval(variable(id, axis), true) as RatNum
        return v.bigIntNumerator.toDouble() / v.bigIntDenominator.toDouble()
    }

    Pair(
        Pair(getVariable("SHOVEL", "x"), getVariable("SHOVEL", "y")),
        Pair(getVariable("X", "x"), getVariable("X", "y"))
    )
}