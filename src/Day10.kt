import java.io.File
import java.util.LinkedList
import java.util.PriorityQueue
import kotlin.math.min

fun main() {

    data class Region(
        val map: List<String>,
        val robots: List<Pair<Int, Int>>,
        val shelters: List<Pair<Int, Int>>,
    )

    val shifts = listOf(Pair(-1, 0), Pair(1, 0), Pair(0, -1), Pair(0, 1))

    fun parse(input: List<String>): List<Region> {
        val regions = mutableListOf<Region>()

        var map = mutableListOf<String>()
        var robots = mutableListOf<Pair<Int, Int>>()
        var shelters = mutableListOf<Pair<Int, Int>>()

        input.forEach { line ->
            if (line.isBlank()) {
                regions.add(Region(map, robots, shelters))
                map = mutableListOf()
                robots = mutableListOf()
                shelters = mutableListOf()
            } else {
                for (p in line.indices) {
                    when (line[p]) {
                        '@' -> robots.add(Pair(map.size, p))
                        'S' -> shelters.add(Pair(map.size, p))
                    }
                }
                map.add(line.replace("@", ".").replace("S", "."))
            }
        }

        if (map.isNotEmpty()) regions.add(Region(map, robots, shelters))

        return regions
    }

    fun bfs(map: List<String>, starts: List<Pair<Int, Int>>): Array<IntArray> {
        val distances = Array(map.size) { IntArray(map[0].length) { Int.MAX_VALUE } }
        val queue = LinkedList<Pair<Int, Int>>()

        queue.addAll(starts)
        starts.forEach { [val y, val x] -> distances[y][x] = 0 }

        while (queue.isNotEmpty()) {
            [val y, val x] = queue.removeFirst()
            val dist = distances[y][x]

            shifts
                .mapNotNull { [val sy, val sx] ->
                    if (map[y + sy][x + sx] == '.' && distances[y + sy][x + sx] == Int.MAX_VALUE) {
                        Pair(y + sy, x + sx)
                    } else null
                }
                .forEach { [val y, val x] ->
                    queue.add(Pair(y, x))
                    distances[y][x] = dist + 1
                }
        }

        return distances
    }

    fun part1(input: List<String>) = parse(input).map { (val map, val robots, val shelters) ->
        val distances = bfs(map, robots)
        shelters.sumOf { [val y, val x] -> distances[y][x].toLong() }
    }.reduceRight { i, acc -> acc * i }

    fun part2(input: List<String>) = parse(input).map { (val map, val robots, val shelters) ->
        val distances = mutableMapOf<List<Pair<Int, Int>>, Int>()
        val heuristic = bfs(map, shelters)
        val queue = PriorityQueue(compareBy<List<Pair<Int, Int>>> { distances[it]!! + it.maxOf { [val y, val x] -> heuristic[y][x] } })

        distances[robots] = 0
        queue.add(robots)

        repeat(200000) {
            val positions = queue.remove()

            shifts.forEach { [val sy, val sx] ->
                val newPositions = positions.map { [val y, val x] ->
                    if (map[y + sy][x + sx] == '.') Pair(y + sy, x + sx) else Pair(y, x)
                }

                val newDistance = distances.getOrDefault(newPositions, Int.MAX_VALUE)
                val sheltersDistance = distances.getOrDefault(shelters, Int.MAX_VALUE)
                if (distances[positions]!! + 1 < min(newDistance, sheltersDistance)) {
                    distances[newPositions] = distances[positions]!! + 1
                    queue.add(newPositions)
                }
            }
        }

        distances[shelters]!!
    }.reduceRight { i, acc -> acc * i }

    val input = File("src/Day10.txt").readLines()

    println(part1(input))
    println(part2(input))
}
