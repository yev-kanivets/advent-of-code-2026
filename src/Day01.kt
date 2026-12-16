import java.io.File

fun main() {

    fun order(input: List<String>) = input
        .groupBy { it.toInt() }.toList()
        .sortedBy { it.second.size }
        .map { it.first }

    fun part1(input: List<String>) = order(input)
        .takeLast(3)
        .reduce { acc, i -> acc * i }

    fun part2(input: List<String>) = order(input)
        .take(3)
        .reduce { acc, i -> acc * i }

    val input = File("src/Day01.txt").readLines()

    println(part1(input))
    println(part2(input))
}
