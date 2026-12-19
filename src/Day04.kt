import java.io.File

fun main() {

    fun findInstructionLength(barcode: String): Int {
        for (i in 1..barcode.lastIndex) {
            val instruction = MutableList(i) { '?' }
            for (j in barcode.indices) {
                when {
                    instruction[j % i] == '?' -> instruction[j % i] = barcode[j]
                    instruction[j % i] == barcode[j] -> continue
                    barcode[j] == '?' -> continue
                    else -> instruction[0] = 'x'
                }
            }
            if (instruction[0] != 'x') return instruction.size
        }
        return barcode.length
    }

    fun part1(input: List<String>) = input.sumOf { findInstructionLength(it) }

    fun part2(input: List<String>) = findInstructionLength(input.joinToString(separator = ""))

    val input = File("src/Day04.txt").readLines()

    println(part1(input))
    println(part2(input))
}
