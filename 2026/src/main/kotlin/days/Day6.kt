package days

import xyz.epicebic.aoc.util.Grid
import xyz.epicebic.aoc.util.GridPoint
import kotlin.collections.getOrPut
import kotlin.collections.mutableSetOf
import kotlin.math.roundToInt
import kotlin.math.sqrt

class Day6 : Day(6) {

  val demo = """
    7-8
    6-9,8
    1-4,6
    5-7,6,2
    9-2,4
    3-1
    8-3
  """.trimIndent()

  override fun partOne(inputLines: List<String>): Any {
    val wiring: Map<Int, MutableSet<Int>> = buildMap {
      for ((left, right) in inputLines.map { it.split('-', limit = 2) }) {
        val leftNumber = left.toInt()
        val rightNumbers = right.split(',').map(String::toInt)
        val leftSet = getOrPut(leftNumber) { mutableSetOf() }

        for (light in rightNumbers) {
          leftSet.add(light)
          getOrPut(light) { mutableSetOf() }.add(leftNumber)
        }
      }
    }

    val n = sqrt(wiring.size.toDouble()).roundToInt()
    val grid = Grid(MutableList(n) { MutableList(n) { 0 } })
    val placed = mutableSetOf<Int>()

    fun place(point: GridPoint, light: Int) {
      grid.set(point, light)
      placed.add(light)
    }

    val corner = wiring.entries.first { it.value.size == 2 }.key
    place(GridPoint(0, 0), corner)

    for (col in 1 until n) {
      val prev = grid.look(GridPoint(0, col - 1))!!
      val next = wiring.getValue(prev).first { it !in placed && wiring.getValue(it).size <= 3 }
      place(GridPoint(0, col), next)
    }

    for (row in 1 until n) {
      for (col in 0 until n) {
        val above = grid.look(GridPoint(row - 1, col))!!
        val next = wiring.getValue(above).first { it !in placed }
        place(GridPoint(row, col), next)
      }
    }

    return grid.look(n / 2, n / 2)!!
  }

  override fun partTwo(inputLines: List<String>): Any {
    val wiring: Map<Int, MutableSet<Int>> = buildMap {
      for ((left, right) in inputLines.map { it.split('-', limit = 2) }) {
        val leftNumber = left.toInt()
        val rightNumbers = right.split(',').map(String::toInt)
        val leftSet = getOrPut(leftNumber) { mutableSetOf() }

        for (light in rightNumbers) {
          leftSet.add(light)
          getOrPut(light) { mutableSetOf() }.add(leftNumber)
        }
      }
    }

    val n = sqrt(wiring.size.toDouble()).roundToInt()
    val grid = Grid(MutableList(n) { MutableList(n) { 0 } })
    val placed = mutableSetOf<Int>()

    fun place(point: GridPoint, light: Int) {
      grid.set(point, light)
      placed.add(light)
    }

    val corner = wiring.entries.first { it.value.size == 2 }.key
    place(GridPoint(0, 0), corner)

    for (col in 1 until n) {
      val prev = grid.look(GridPoint(0, col - 1))!!
      val next = wiring.getValue(prev).first { it !in placed && wiring.getValue(it).size <= 3 }
      place(GridPoint(0, col), next)
    }

    for (row in 1 until n) {
      for (col in 0 until n) {
        val above = grid.look(GridPoint(row - 1, col))!!
        val next = wiring.getValue(above).first { it !in placed }
        place(GridPoint(row, col), next)
      }
    }

    val pos = mutableMapOf<Int, GridPoint>()
    for (row in 0 until n) for (col in 0 until n) {
      pos[grid.look(GridPoint(row, col))!!] = GridPoint(row, col)
    }

    val targets = mapOf(
      1 to GridPoint(47, 30),
      2 to GridPoint(29, 59),
      3 to GridPoint(56, 35)
    )

    val orientations = listOf<(GridPoint) -> GridPoint>(
      { GridPoint(it.x, it.y) },
      { GridPoint(it.x, -it.y) },
      { GridPoint(-it.x, it.y) },
      { GridPoint(-it.x, -it.y) },
      { GridPoint(it.y, it.x) },
      { GridPoint(it.y, -it.x) },
      { GridPoint(-it.y, it.x) },
      { GridPoint(-it.y, -it.x) },
    )

    fun orient(): (Int) -> GridPoint {
      for (func in orientations) {
        val a = func(pos.getValue(1))
        val b = func(pos.getValue(2))
        val dx = b.x - a.x
        val dy = b.y - a.y
        val tx = targets.getValue(2).x - targets.getValue(1).x
        val ty = targets.getValue(2).y - targets.getValue(1).y

        val scale = if (dx != 0) tx / dx else ty / dy
        if (scale <= 0 || dx * scale != tx || dy * scale != ty) continue

        val offX = targets.getValue(1).x - a.x * scale
        val offY = targets.getValue(1).y - a.y * scale

        fun project(id: Int): GridPoint {
          val project = func(pos.getValue(id))
          return GridPoint(project.x * scale + offX, project.y * scale + offY )
        }

        if (project(3) == targets.getValue(3)) return ::project
      }

      error("not possible dude")
    }

    val project = orient()
    return project(2026).toCoordinateString()
  }
}
