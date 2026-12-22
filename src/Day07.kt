import java.io.File

fun main() {

    fun locate(locationName: String, map: List<String>): Pair<Int, Int> {
        val prefix = "$locationName is "
        val location = map.find { it.startsWith(prefix) } ?: throw IllegalArgumentException("$locationName is invalid")
        val instruction = location.removePrefix(prefix)

        return when {
            instruction.startsWith("at") -> instruction.removePrefix("at ").split(",")
                .let { Pair(it[0].toInt(), it[1].toInt()) }

            instruction.startsWith("between") -> {
                val locationNames = instruction.removePrefix("between ").split(" and ").map { it.trim() }
                (val x1 = first, val y1 = second) = locate(locationNames[0], map)
                (val x2 = first, val y2 = second) = locate(locationNames[1], map)
                Pair((x1 + x2) / 2, (y1 + y2) / 2)
            }

            instruction.contains(" from ") -> {
                val parts = instruction.split(" from ")
                (val dx = first, val dy = second) = parts[0].split(",").let { Pair(it[0].toInt(), it[1].toInt()) }
                val locationName = parts[1].trim()
                (val x2 = first, val y2 = second) = locate(locationName, map)
                Pair(x2 + dx, y2 + dy)
            }

            else -> throw IllegalArgumentException("$instruction is invalid")
        }
    }

    fun part1(input: List<String>) = locate("SHOVEL", input)

    fun part2(input: List<String>) = "System of linear equations, not gonna solve it"

    val input = File("src/Day07.txt").readLines()

    println(part1(input))
    println(part2(input))
}
