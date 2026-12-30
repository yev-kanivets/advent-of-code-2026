import java.io.File

fun main() {

    data class Condition(val constant: Long, val less: Boolean)

    data class Op(val constant: Long, val sign: Int, val condition: Condition?) {

        fun checkCondition(acc: Long): Boolean {
            if (condition == null) return true
            return (condition.less && acc < condition.constant) || (!condition.less && acc > condition.constant)
        }
    }

    fun parse(input: List<String>) = input.map { line ->
        val parts = line.removePrefix("acc = ").split(" ")
        [val constant, val sign] = if (parts[0] == "acc") Pair(parts[2].toLong(), 1) else Pair(parts[0].toLong(), -1)
        val condition = if (parts.size > 6) Condition(parts[6].toLong(), parts[5] == "<") else null
        Op(constant, sign, condition)
    }

    fun part1(input: List<String>) = parse(input).let { operations ->
        var acc = 2026L
        operations.forEach { op -> if (op.checkCondition(acc)) acc = acc * op.sign + op.constant }
        acc
    }

    fun List<LongRange>.revert(op: Op): List<LongRange> =
        if (op.sign == 1) map { (it.first - op.constant)..(it.last - op.constant) }
        else asReversed().map { (op.constant - it.last)..(op.constant - it.first) }

    fun List<LongRange>.clip(from: Long = Long.MIN_VALUE, to: Long = Long.MAX_VALUE): List<LongRange> =
        mapNotNull { range -> (maxOf(range.first, from)..minOf(range.last, to)).takeUnless { it.isEmpty() } }

    fun List<LongRange>.join(range: List<LongRange>): List<LongRange> {
        if (isEmpty()) return range
        if (range.isEmpty() || last().last + 1 != range.first().first) return this + range
        return buildList {
            addAll(this@join.dropLast(1))
            addAll(listOf(this@join.last().first..range.first().last))
            addAll(range.drop(1))
        }
    }

    fun part2(input: List<String>) = parse(input).let { operations ->
        var ranges = listOf(2026L..2026L)

        operations.reversed().forEach { op ->
            val revRanges = ranges.revert(op)
            ranges = when {
                op.condition == null -> revRanges
                op.condition.less -> revRanges.clip(to = op.condition.constant - 1).join(ranges.clip(from = op.condition.constant))
                else -> ranges.clip(to = op.condition.constant).join(revRanges.clip(from = op.condition.constant + 1))
            }
        }

        ranges.sumOf { it.last - it.first + 1 }
    }

    val input = File("src/Day11.txt").readLines()

    println(part1(input))
    println(part2(input))
}
