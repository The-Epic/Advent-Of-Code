package days

class Day5 : Day(5) {
  override fun partOne(inputLines: List<String>): Any {
    val buttons = inputLines.first()/*demo*/.split(" ").map {
      val strip = it.replace("[", "").replace("]", "")
      if (strip.contains(Instruction.Swap.symbol)) {
        val (left, right) = strip.split("->")
        return@map Button(left.toLong(), right.toLong(), Instruction.Swap)
      } else if (strip.startsWith(Instruction.Multiply.symbol)) {
        return@map Button(strip.replace("*", "").toLong(), 0, Instruction.Multiply)
      } else if (strip.startsWith(Instruction.Divide.symbol)) {
        return@map Button(strip.replace("/", "").toLong(), 0, Instruction.Divide)
      } else if (strip.startsWith(Instruction.Octal.symbol)) {
        return@map Button(0, 0, Instruction.Octal)
      } else if (strip.startsWith(Instruction.Backspace.symbol)) {
        return@map Button(0, 0, Instruction.Backspace)
      } else {
        return@map Button(strip.toLong(), 0, Instruction.Value)
      }
    }

    val generated = mutableListOf<List<Button>>()
    generate(buttons, generated, listOf(), 1)

    return generated.map { calcuate(it) }.distinct().sum()
  }

  override fun partTwo(inputLines: List<String>): Any {
    val demo = "[9] [*9] [/2] [1->9] [oct] [bksp]"
    val buttons = inputLines.first().split(" ").map {
      val strip = it.replace("[", "").replace("]", "")
      if (strip.contains(Instruction.Swap.symbol)) {
        val (left, right) = strip.split("->")
        return@map Button(left.toLong(), right.toLong(), Instruction.Swap)
      } else if (strip.startsWith(Instruction.Multiply.symbol)) {
        return@map Button(strip.replace("*", "").toLong(), 0, Instruction.Multiply)
      } else if (strip.startsWith(Instruction.Divide.symbol)) {
        return@map Button(strip.replace("/", "").toLong(), 0, Instruction.Divide)
      } else if (strip.startsWith(Instruction.Octal.symbol)) {
        return@map Button(0, 0, Instruction.Octal)
      } else if (strip.startsWith(Instruction.Backspace.symbol)) {
        return@map Button(0, 0, Instruction.Backspace)
      } else {
        return@map Button(strip.toLong(), 0, Instruction.Value)
      }
    }

    val max = 9999
    val range = 0L..9999L
    val seen = BooleanArray(max + 1)
    val queue = IntArray(max + 1)
    var head = 0
    var tail = 0

    seen[0] = true
    queue[tail++] = 0

    while (head < tail) {
      val current = queue[head++].toLong()

      for ((left, right, instruction) in buttons) {
        val next = instruction.func(current, left, right)
        if (next !in range) continue
        val n = next.toInt()
        if (!seen[n]) {
          seen[n] = true
          queue[tail++] = n
        }
      }
    }

    return seen.indices.filter { seen[it] }.sumOf { it.toLong() }
  }

  private fun generate(buttons: List<Button>, generated: MutableList<List<Button>>, calculate: List<Button>, currentSize: Int) {
    if (currentSize <= 3) {
      for (button in buttons) {
        if (!button.instruction.canStart && currentSize == 1) continue
        val next = calculate.toMutableList()
        next.add(button)
        generated.add(next)
        generate(buttons, generated, next, currentSize + 1)
      }
    }
  }

  private fun calcuate(buttons: List<Button>): Long {
    var start = 0L
    for ((left, right, instruction) in buttons) {
      start = instruction.func(start, left, right)
    }
    return start
  }

  private data class Button(val left: Long, val right: Long, val instruction: Instruction) {
    override fun toString(): String {
      return buildString {
        append('[')
        if (instruction == Instruction.Swap) {
          append(left)
          append(instruction.symbol)
          append(right)
        } else {
          append(instruction.symbol)
          if (left != 0L) {
            append(left)
          }
        }
        append(']')
      }
    }
  }

  private enum class Instruction(val func: (Long, Long, Long) -> Long, val symbol: String, val canStart: Boolean = true) {
    Multiply({ on, left, _ -> on * left }, "*", false),
    Divide({ on, left, _ -> on / left }, "/", false),
    Swap({ on, left, right -> on.toString().replace(left.toString(), right.toString()).toLong() }, "->"),
    Octal({ on, _, _ -> on.toString(8).toLong() }, "oct", false),
    Backspace({ on, _, _ -> on / 10 }, "bksp", false),
    Value({ on, left, _ -> (on * 10) + left }, "")
  }
}
