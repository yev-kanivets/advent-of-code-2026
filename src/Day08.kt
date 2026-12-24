import java.io.File

fun main() {

    fun parse(input: List<String>) = Triple(
        input[0].substringAfter(": "),
        input[1].substringAfter(": ").toInt(),
        input[2].substringAfter(": ").toInt(),
    )

    fun solve(seed: String, start: Long, length: Int): String {
        var counter = 0L
        var stringLength = seed.length.toLong()

        var passwordIndexes = (start - 1L until start + length - 1L).toList()

        while (stringLength < start + length) {
            counter++
            stringLength += counter
        }

        while (passwordIndexes.any { it >= seed.length }) {
            val range = (stringLength - counter) until stringLength

            passwordIndexes = passwordIndexes.map {
                if (it in range) {
                    counter - 1 + (range.last - it)
                } else it
            }

            stringLength -= counter
            counter--
        }

        return passwordIndexes.map { seed[it.toInt()] }.joinToString(separator = "")
    }

    fun part1(input: List<String>) = parse(input).let { [seed, start, length] -> solve(seed, start.toLong(), length) }

    fun part2(input: List<String>) = parse(input).let { [seed, start, length] ->
        solve(seed, 100000000000000L + start, length)
    }

    val input = File("src/Day08.txt").readLines()

    println(part1(input))
    println(part2(input))
}
