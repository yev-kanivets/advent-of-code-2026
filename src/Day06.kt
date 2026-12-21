import java.io.File
import kotlin.math.abs

@OptIn(ExperimentalStdlibApi::class)
fun main() {

    fun parse(input: List<String>): Map<Int, Set<Int>> {
        val manual = mutableMapOf<Int, Set<Int>>()
        input.forEach { it ->
            val [node, connections] = it.split("-").let {
                it[0].toInt() to it[1].split(",").map { it.toInt() }.toSet()
            }
            manual[node] = manual.getOrPutIfMissing(node) { emptySet() }.union(connections)
            connections.forEach {
                manual[it] = manual.getOrPutIfMissing(it) { emptySet() }.union(setOf(node))
            }
        }
        return manual
    }

    fun part1(input: List<String>): Int {
        var manual = parse(input)

        while (manual.size > 1) {
            manual = manual.filter { it.value.size == 4 }
            manual = manual.mapValues { node -> node.value.filter { manual.containsKey(it) }.toSet() }
        }

        return manual.keys.first()
    }

    fun graphDistance(start: Int, end: Int, manual: Map<Int, Set<Int>>): Int {
        val visited = mutableSetOf(start)
        var result = 0

        while (!visited.contains(end)) {
            visited.addAll(visited.flatMap { manual[it]?.filterNot { visited.contains(it) } ?: emptyList() })
            result++
        }

        return result
    }

    fun part2(input: List<String>): Pair<Int, Int>? {
        val manual = parse(input)

        val dots = listOf(Pair(47, 30), Pair(29, 59), Pair(56, 35), Pair(40, 46))
        val graphDistances = listOf(1, 2, 3, 849).map { graphDistance(2026, it, manual) }

        for (x in  0 until 100) {
            for (y in 0 until 100) {
                val distances = dots.map { dot -> (abs(x - dot.first) + abs(y - dot.second)) }
                if (distances == graphDistances) return Pair(x, y)
            }
        }

        return null
    }

    val input = File("src/Day06.txt").readLines()

    println(part1(input))
    println(part2(input))
}
