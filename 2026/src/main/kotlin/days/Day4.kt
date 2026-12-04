package days

class Day4 : Day(4) {
  override fun partOne(inputLines: List<String>): Any {
    return inputLines.sumOf { barcode ->
      val barcodeLength = barcode.length
      val knownCharacters = barcode.withIndex().filter { it.value != '?' }

      val smallestPeriod = (1..barcodeLength).first { periodLength ->
        val pattern = arrayOfNulls<Char>(periodLength)

        knownCharacters.all { (index, char) ->
          val slot = index % periodLength
          val existingChar = pattern[slot]

          if (existingChar == null) {
            pattern[slot] = char
            true
          } else {
            existingChar == char
          }
        }
      }

      smallestPeriod
    }
  }

  override fun partTwo(inputLines: List<String>): Any {
    return partOne(listOf(inputLines.joinToString("")))
  }
}
