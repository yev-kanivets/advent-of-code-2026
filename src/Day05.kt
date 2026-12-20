import java.io.File

sealed class Operation {

    abstract fun execute(input: Int): Int

    data class Append(val digit: Int) : Operation() {

        override fun execute(input: Int) = input * 10 + digit
    }

    data class Multiply(val multiplicator: Int) : Operation() {

        override fun execute(input: Int) = input * multiplicator
    }

    data class Divide(val divider: Int) : Operation() {

        override fun execute(input: Int) = input / divider
    }

    data class Replace(val old: Int, val new: Int) : Operation() {

        override fun execute(input: Int) = input.toString().replace(old.digitToChar(), new.digitToChar()).toInt()
    }

    object Oct : Operation() {

        override fun execute(input: Int): Int {
            var decimal = input
            val octal = MutableList(0) { 0 }

            while (decimal != 0) {
                octal.add(decimal % 8)
                decimal /= 8
            }

            return if (octal.isEmpty()) 0
            else octal.reversed().joinToString("").toInt()
        }
    }

    object Bksp : Operation() {

        override fun execute(input: Int) = input / 10
    }

    companion object {

        fun init(from: String) = when {
            from == "bksp" -> Bksp
            from == "oct" -> Oct
            from.contains("->") -> from.split("->".toRegex()).let { Replace(it[0].toInt(), it[1].toInt()) }
            from.contains("/") -> Divide(from.removePrefix("/").toInt())
            from.contains("*") -> Multiply(from.removePrefix("*").toInt())
            else -> Append(from.toInt())
        }
    }
}

fun main() {

    fun parse(input: String) = input.split(" ").map { Operation.init(it.removePrefix("[").removeSuffix("]")) }

    fun solve(operations: List<Operation>, times: Int): Int {
        var numbers = setOf(0)
        repeat(times) {
            val newNumbers = operations.flatMap { operation ->
                numbers.mapNotNull {
                    val result = operation.execute(it)
                    if (result >= 10000) null else result
                }
            }
            numbers = numbers.union(newNumbers)
        }
        return numbers.sum()
    }

    fun part1(input: String) = solve(parse (input), times = 3)

    fun part2(input: String) = solve(parse (input), times = 100)

    val input = File("src/Day05.txt").readText()

    println(part1(input))
    println(part2(input))
}
