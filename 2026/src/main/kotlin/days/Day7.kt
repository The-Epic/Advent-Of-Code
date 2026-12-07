package days

import com.microsoft.z3.Context
import com.microsoft.z3.Expr
import com.microsoft.z3.IntNum
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealExpr
import com.microsoft.z3.Status
import xyz.epicebic.aoc.util.GridPoint

class Day7 : Day(7) {

  val demo = """
    A is at 10606,13707
    B is +17,-161 from A
    C is -91,+60 from D
    E is at 10379,13888
    G is +0,-0 from H
    SHOVEL is between F and C
    F is at 9960,13817
    D is between E and B
  """.trimIndent().split("\n")

  private val directRegex = Regex("(\\w+) is at (-?\\d+),(-?\\d+)")
  private val distanceRegex = Regex("(\\w+) is ([+-]\\d+),([+-]\\d+) from (\\w+)")
  private val betweenRegex = Regex("(\\w+) is between (\\w+) and (\\w+)")

  private sealed interface Location {
    val name: String
  }

  private data class Direct(override val name: String, val point: GridPoint) : Location
  private data class Offset(override val name: String, val offset: GridPoint, val source: String) : Location
  private data class Between(override val name: String, val first: String, val second: String) : Location

  private fun parse(line: String): Location? =
    directRegex.matchEntire(line)?.destructured?.let { (name, x, y) ->
      Direct(name, GridPoint(x.toInt(), y.toInt()))
    } ?: distanceRegex.matchEntire(line)?.destructured?.let { (name, x, y, src) ->
      Offset(name, GridPoint(x.toInt(), y.toInt()), src)
    } ?: betweenRegex.matchEntire(line)?.destructured?.let { (name, a, b) ->
      Between(name, a, b)
    }

  override fun partOne(inputLines: List<String>): Any {
    val locations = inputLines
      .mapNotNull { parse(it.trim()) }
      .associateBy { it.name }

    val cache = mutableMapOf<String, GridPoint?>()

    fun resolve(name: String): GridPoint? {
      if (cache.containsKey(name)) return cache[name]

      val point = when (val loc = locations[name]) {
        null -> null
        is Direct -> loc.point
        is Offset -> resolve(loc.source)?.plus(loc.offset)
        is Between -> resolve(loc.first)?.let { a ->
          resolve(loc.second)?.let { b -> a.midpoint(b) }
        }
      }

      cache[name] = point
      return point
    }

    return resolve("SHOVEL")!!.toCoordinateString()
  }

  override fun partTwo(inputLines: List<String>): Any {
    val locations = inputLines.mapNotNull { parse(it.trim()) }

    return Context().use { ctx ->
      val solver = ctx.mkSolver()
      val vars = mutableMapOf<String, Pair<RealExpr, RealExpr>>()
      val two = ctx.mkReal(2)

      fun point(name: String) = vars.getOrPut(name) {
        ctx.mkRealConst("${name}_x") to ctx.mkRealConst("${name}_y")
      }

      for (loc in locations) {
        when (loc) {
          is Direct -> {
            val (x, y) = point(loc.name)
            solver.add(ctx.mkEq(x, ctx.mkReal(loc.point.x)))
            solver.add(ctx.mkEq(y, ctx.mkReal(loc.point.y)))
          }

          is Offset -> {
            val (ax, ay) = point(loc.name)
            val (bx, by) = point(loc.source)
            solver.add(ctx.mkEq(ax, ctx.mkAdd(bx, ctx.mkReal(loc.offset.x))))
            solver.add(ctx.mkEq(ay, ctx.mkAdd(by, ctx.mkReal(loc.offset.y))))
          }

          is Between -> {
            val (cx, cy) = point(loc.name)
            val (ax, ay) = point(loc.first)
            val (bx, by) = point(loc.second)
            solver.add(ctx.mkEq(ctx.mkMul(cx, two), ctx.mkAdd(ax, bx)))
            solver.add(ctx.mkEq(ctx.mkMul(cy, two), ctx.mkAdd(ay, by)))
          }
        }
      }

      check(solver.check() == Status.SATISFIABLE) { "Z3 found no solution" }

      fun Expr<*>.toLong(): Long {
        check(this is RatNum) { "X is not possible" }
        return numerator.int64 / denominator.int64
      }

      val model = solver.model
      val (px, py) = point("X")
      "${model.eval(px, true).toLong()},${model.eval(py, true).toLong()}"
    }
  }

}
