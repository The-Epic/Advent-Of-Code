package days

class Day1 : Day(1) {
  override fun partOne(inputLines: List<String>): Any {
    val counts = inputLines.map { it.toInt() }.groupingBy { it }.eachCount().toList().sortedByDescending { it.second }.map { it.first }
    val (firstCommon, secondCommon, thirdCommon) = counts

    return firstCommon * secondCommon * thirdCommon
  }

  override fun partTwo(inputLines: List<String>): Any {
    val counts = inputLines.map { it.toInt() }.groupingBy { it }.eachCount().toList().sortedByDescending { it.second }.map { it.first }.reversed()
    val (firstCommon, secondCommon, thirdCommon) = counts

    return firstCommon * secondCommon * thirdCommon
  }
}
