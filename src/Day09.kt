import java.io.File

fun main() {

    data class Check(
        val shift: Pair<Int, Int>,
        val values: List<Char>,
    )

    data class Trace(
        val char: Char,
        val noChecks: List<Check>,
        val yesChecks: List<Check>,
        val cost: Int,
    ) {
        fun neighbors(p: Pair<Int, Int>) =
            yesChecks.map { p.first + it.shift.first to p.second + it.shift.second }
    }

    val traces = listOf(
        Trace(
            char = '|',
            noChecks = listOf(Check(Pair(0, 1), listOf('J', '7', '-')), Check(Pair(0, -1), listOf('L', 'F', '-'))),
            yesChecks = listOf(Check(Pair(-1, 0), listOf('F', '7', '|', '.')), Check(Pair(1, 0), listOf('L', 'J', '|', '.'))),
            cost = 2
        ),
        Trace(
            char = '-',
            noChecks = listOf(Check(Pair(-1, 0), listOf('F', '7', '|')), Check(Pair(1, 0), listOf('L', 'J', '|'))),
            yesChecks = listOf(Check(Pair(0, 1), listOf('J', '7', '-', '.')), Check(Pair(0, -1), listOf('L', 'F', '-', '.'))),
            cost = 3
        ),
        Trace(
            char = 'F',
            noChecks = listOf(Check(Pair(-1, 0), listOf('F', '7', '|')), Check(Pair(0, -1), listOf('L', 'F', '-'))),
            yesChecks = listOf(Check(Pair(1, 0), listOf('L', 'J', '|', '.')), Check(Pair(0, 1), listOf('J', '7', '-', '.'))),
            cost = 5
        ),
        Trace(
            char = '7',
            noChecks = listOf(Check(Pair(-1, 0), listOf('F', '7', '|')), Check(Pair(0, 1), listOf('J', '7', '-'))),
            yesChecks = listOf(Check(Pair(1, 0), listOf('L', 'J', '|', '.')), Check(Pair(0, -1), listOf('L', 'F', '-', '.'))),
            cost = 7
        ),
        Trace(
            char = 'L',
            noChecks = listOf(Check(Pair(1, 0), listOf('L', 'J', '|')), Check(Pair(0, -1), listOf('L', 'F', '-'))),
            yesChecks = listOf(Check(Pair(-1, 0), listOf('F', '7', '|', '.')), Check(Pair(0, 1), listOf('J', '7', '-', '.'))),
            cost = 11
        ),
        Trace(
            char = 'J',
            noChecks = listOf(Check(Pair(1, 0), listOf('L', 'J', '|')), Check(Pair(0, 1), listOf('J', '7', '-'))),
            yesChecks = listOf(Check(Pair(-1, 0), listOf('F', '7', '|', '.')), Check(Pair(0, -1), listOf('L', 'F', '-', '.'))),
            cost = 13
        )
    )

    fun parse(input: List<String>): Array<CharArray> {
        val height = input.size + 2
        val width = input[0].length + 2

        val board = Array(height) { CharArray(width) { '#' } }
        for (i in 1 until height - 1) {
            for (j in 1 until width - 1) {
                board[i][j] = input[i - 1][j - 1]
            }
        }

        return board
    }

    fun possibleTraces(board: Array<CharArray>, i: Int, j: Int) = traces.filter { (val noChecks, val yesChecks) ->
        val yes = yesChecks.all { (val shift, val values) ->
            board[i + shift.first][j + shift.second] in values
        }
        val no = noChecks.all { (val shift, val values) ->
            board[i + shift.first][j + shift.second] !in values
        }
        return@filter yes && no
    }

    fun closesLoop(trace: Trace, forced: Char, board: Array<CharArray>, origin: Pair<Int, Int>): Boolean {
        val [start, end] = trace.neighbors(origin)
        val [sx, sy] = start
        val old = board[sx][sy]
        if (old == '.') board[sx][sy] = forced

        var prev = origin
        var cur = start
        while (cur != end) {
            val t = traces.find { it.char == board[cur.first][cur.second] } ?: break
            val next = t.neighbors(cur).first { it != prev }
            prev = cur
            cur = next
        }
        board[sx][sy] = old

        return cur == end
    }

    fun optimize(possibleTraces: List<Trace>, board: Array<CharArray>, i: Int, j: Int) = possibleTraces.filter { trace ->
        board[i][j] = trace.char
        val options = trace.neighbors(i to j).map { [x, y] -> possibleTraces(board, x, y) }
        val keep = options.any { it.size != 1 } ||
            !closesLoop(trace, options.first().first().char, board, i to j)
        board[i][j] = '.'
        keep
    }

    fun restore(board: Array<CharArray>, shouldOptimize: Boolean): Array<CharArray> {
        val height = board.size
        val width = board[0].size
        var restored = 0

        do {
            restored = 0
            for (i in 1 until height - 1) {
                for (j in 1 until width - 1) {
                    if (board[i][j] == '.') {
                        var possibleTraces = possibleTraces(board, i, j)

                        if (shouldOptimize && possibleTraces.size == 2) {
                            possibleTraces = optimize(possibleTraces, board, i, j)
                        }

                        if (possibleTraces.size == 1) {
                            board[i][j] = possibleTraces.first().char
                            restored++
                        }
                    }
                }
            }
        } while (restored != 0)

        return board
    }

    fun estimate(board: Array<CharArray>): Long {
        val height = board.size
        val width = board[0].size
        var price = 0L

        for (i in 1 until height - 1) {
            for (j in 1 until width - 1) {
                val positionFactor = i + 1000 * (j - 1)
                val traceCost = traces.find { it.char == board[i][j] }?.cost ?: 0
                price += positionFactor * traceCost
            }
        }

        return price
    }

    fun part1(input: List<String>) = estimate(restore(parse(input), false))

    fun part2(input: List<String>) = estimate(restore(parse(input), true))

    val input = File("src/Day09.txt").readLines()

    println(part1(input))
    println(part2(input))
}
