import days.*
import xyz.epicebic.aoc.util.readResourceLines
import kotlin.time.measureTimedValue

fun main(args: Array<String>) {
    val days = listOf<Day>(
        Day7(),
        Day6(),
        Day5(),
        Day4(),
        Day2(),
        Day1(),
    )

    if (args.isNotEmpty() && args[0] == "single") {
        val day = days.first()
        runDay(day)
        return
    }

    for (day in days.reversed()) {
        runDay(day)
    }
}

private fun runDay(day: Day) {
    val id = day.number
    val inputLines = readResourceLines("input-$id.txt").dropLastWhile { it.isBlank() }
    println("Day $id")

    val partOne = measureTimedValue {
        day.partOne(inputLines)
    }
    println("Part One: ${partOne.value} (${partOne.duration.inWholeMilliseconds}ms)")

    val partTwo = measureTimedValue {
        day.partTwo(inputLines)
    }
    println("Part Two: ${partTwo.value} (${partTwo.duration.inWholeMilliseconds}ms)")
}
