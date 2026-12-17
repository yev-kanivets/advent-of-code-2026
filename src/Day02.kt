import java.io.File

fun main() {

    fun execute(program: List<Int>): Int {
        var distance = 0
        var position = 0

        program.forEach {
            distance += (it - position - 1).mod(6) + 1
            position = it
        }

        return distance
    }

    fun part1(input: List<Int>) = execute(input)

    fun part2(input: List<Int>): Int {
        val comparator = compareBy<Int> { it != 0 }.thenByDescending { it }
        val program = input.sortedWith(comparator)
        return execute(program)
    }

    val order = "roygbv"
    val input = File("src/Day02.txt").readText().mapNotNull { order.indexOf(it) }

    println(part1(input))
    println(part2(input))
}
