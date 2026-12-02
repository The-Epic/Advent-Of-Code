package days

class Day2 : Day(2) {
  override fun partOne(inputLines: List<String>): Any {
    val order = "roygbv"
    val programLine = inputLines.first()
    val program = programLine.toCharArray()

    var distance = 0
    var previousOp: Char = 'r'
    for (operator in program) {
      val requiredIndex = order.indexOf(operator)
      val previousIndex = order.indexOf(previousOp)

      if (requiredIndex == previousIndex) {
        distance += 6
        continue
      }

      if (previousIndex > requiredIndex) {
        val toAdd = 6 - (previousIndex + 1)
        val total = toAdd + (requiredIndex + 1)

        distance += total
        previousOp = operator
        continue
      }

      distance += (requiredIndex - previousIndex)
      previousOp = operator
    }

    return distance
  }

  override fun partTwo(inputLines: List<String>): Any {
    val programLine = inputLines.first()
    val program = programLine.toCharArray().sortedBy { "rvbgyo".indexOf(it) }.joinToString(separator = "")

    return partOne(listOf(program))
  }
}
