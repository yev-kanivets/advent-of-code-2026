import java.io.File

fun main() {

    val INF = Long.MAX_VALUE / 4
    val SHIFTS = listOf(0 to -1, -1 to 0, 0 to 1, 1 to 0)

    data class Room(val name: Char, val recursive: List<String>, val mundane: List<String>)

    fun parse(input: List<String>): List<Room> {
        val rooms = mutableListOf<Room>()

        var name: Char? = null
        var recursive: MutableList<String>? = null
        var mundane: MutableList<String>? = null

        for (line in input) {
            if (line.startsWith("Room ")) { name = line[6] }
            else if (line.isBlank()) {
                if (recursive == null) recursive = mutableListOf()
                else if (mundane == null) mundane = mutableListOf()
                else {
                    rooms.add(Room(name!!, recursive, mundane))
                    name = null
                    recursive = null
                    mundane = null
                }
            } else {
                if (mundane == null) recursive!!.add(line)
                else mundane.add(line)
            }
        }

        rooms.add(Room(name!!, recursive!!, mundane!!))

        return rooms
    }

    fun bfs(map: List<String>): List<List<Long>> {
        val size = map.size
        val center = size / 2

        val doors = listOf(center to 0, 0 to center, center to size - 1, size - 1 to center)

        return doors.map { door ->
            val dist = Array(size) { LongArray(size) { INF } }.apply { this[door.first][door.second] = 0 }
            val queue = ArrayDeque<Pair<Int, Int>>(0).apply { this.add(door) }

            while (queue.isNotEmpty()) {
                [val y, val x] = queue.removeFirst()

                val sp = SHIFTS
                    .map { [val sy, val sx] -> y + sy to x + sx }
                    .filter { [val sy, val sx] -> sy in 0..<size && sx in 0..<size }
                    .filter { [val sy, val sx] -> map[sy][sx] == '.' }
                    .filter { [val sy, val sx] -> dist[sy][sx] == INF }

                queue.addAll(sp)
                sp.forEach { [val sy, val sx] -> dist[sy][sx] = dist[y][x] + 1 }
            }

            doors.map { [val y, val x] -> dist[y][x] }
        }
    }

    fun part1(input: List<String>) = parse(input).let { rooms ->
        var prev = rooms.map { it to bfs(it.mundane) }

        repeat(9) {
            prev = rooms.map { room ->
                val map = room.recursive
                val size = map.size
                val center = size / 2

                val doors = listOf(center to 0, 0 to center, center to size - 1, size - 1 to center)

                room to doors.mapIndexed { index, door ->
                    val dist = Array(size) { LongArray(size) { INF } }.apply { this[door.first][door.second] = 0 }
                    val from = Array(size) { IntArray(size) { -1 } }.apply { this[door.first][door.second] = index }

                    val queue = ArrayDeque(listOf(door))

                    while (queue.isNotEmpty()) {
                        [val y, val x] = queue.removeFirst()
                        val prevDist = prev.find { it.first.name == map[y][x] }!!.second

                        SHIFTS
                            .map { [val sy, val sx] -> y + sy to x + sx }
                            .forEachIndexed { index, [val sy, val sx] ->
                                if (sy in 0..<size && sx in 0..<size) {
                                    if (dist[sy][sx] > dist[y][x] + prevDist[from[y][x]][index]) {
                                        dist[sy][sx] = dist[y][x] + prevDist[from[y][x]][index] + 1
                                        from[sy][sx] = (index + 2) % 4
                                        queue.add(sy to sx)
                                    }
                                }
                            }
                    }

                    doors.mapIndexed { index, [val y, val x] ->
                        if (dist[y][x] == INF) {
                            INF
                        } else {
                            val prevDist = prev.find { it.first.name == map[y][x] }!!.second
                            dist[y][x] + prevDist[from[y][x]][index]
                        }
                    }
                }
            }
        }

        prev.find { it.first.name == 'T'}!!.second.first()[2]
    }

    fun part2(input: List<String>) = "Happy New Year!"

    val input = File("src/Day12.txt").readLines()

    println(part1(input))
    println(part2(input))
}