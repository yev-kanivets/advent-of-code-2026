import java.io.File
import kotlin.math.min

fun main() {

    fun findSquares(matrix: List<String>, canRotate: Boolean): Int {
        var squares = 0

        val height = matrix.size
        val width = matrix[0].length
        val maxSide = min(height, width)

        for (i in 0 until height) {
            for (j in 0 until width) {
                if (matrix[i][j] == '.') continue
                for (s in 1 until maxSide) {
                    for (d in 0 until if (canRotate) s else 1) {
                        if (i + s >= height || j + s - d >= width || j - d < 0) continue
                        if (matrix[i + d][j + s - d] == '#'
                            && matrix[i + s][j + s - 2 * d] == '#'
                            && matrix[i + s - d][j - d] == '#'
                        ) squares++
                    }
                }
            }
        }

        return squares
    }

    fun part1(input: List<String>) = findSquares(input, false)

    fun part2(input: List<String>) = findSquares(input, true)

    val input = File("src/Day03.txt").readLines()

    println(part1(input))
    println(part2(input))
}
