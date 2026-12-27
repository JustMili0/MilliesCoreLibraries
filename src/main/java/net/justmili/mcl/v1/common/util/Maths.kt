package net.justmili.mcl.v1.common.util

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.function.IntPredicate
import kotlin.math.*

/**
 * Shorthand helpers for math equations
 */
@Suppress("unused")
object Maths {
    const val MAX_INT: Int = Int.MAX_VALUE
    const val MIN_INT: Int = Int.MIN_VALUE
    const val MAX_LONG: Long = Long.MAX_VALUE
    const val MIN_LONG: Long = Long.MIN_VALUE
    const val MAX_FLOAT: Float = Float.MAX_VALUE
    const val MIN_FLOAT: Float = -Float.MAX_VALUE
    const val FNaN: Float = Float.NaN
    const val MAX_DOUBLE: Double = Double.MAX_VALUE
    const val MIN_DOUBLE: Double = -Double.MAX_VALUE
    const val DNaN: Double = Double.NaN
    const val POS_INFINITY: Double = Double.POSITIVE_INFINITY
    const val NEG_INFINITY: Double = Double.NEGATIVE_INFINITY
    const val PI: Double = Math.PI
    const val TWO_PI: Double = PI * 2
    const val HALF_PI: Double = PI / 2
    const val QUARTER_PI: Double = PI / 4
    const val E: Double = Math.E
    const val SQRT_2: Double = 1.4142135623730951
    const val SQRT_3: Double = 1.7320508075688772
    const val GOLDEN_RATIO: Double = 1.618033988749895
    const val DEG_TO_RAD: Double = PI / 180
    const val RAD_TO_DEG: Double = 180 / PI
    const val EPSILON: Double = 1.0E-5
    const val MICROS_PER_NANO: Double = 1.0E-3
    const val MILLIS_PER_NANO: Double = 1.0E-6
    const val SECONDS_PER_NANO: Double = 1.0E-9
    const val MILLIS_PER_MICRO: Double = 1.0E-3
    const val SECONDS_PER_MICRO: Double = 1.0E-6
    const val SECONDS_PER_MILLI: Double = 1.0E-3
    const val TICKS_PER_SECOND: Int = 20
    const val TICKS_PER_MINUTE: Int = TICKS_PER_SECOND * 60
    const val TICKS_PER_HOUR: Int = TICKS_PER_MINUTE * 60
    const val TICKS_PER_DAY: Int = TICKS_PER_HOUR * 24
    private const val FLOAT_STEPS = 1 shl 24
    private val SIN = FloatArray(65536) { kotlin.math.sin(it / 10430.378350470453).toFloat() }
    @JvmField var RANDOM: RandomSource = RandomSource.create()

    /**
     * Sets seed of [RANDOM] to dictate the randomness.
     */
    @JvmStatic fun setSeed(seed: Long) = RANDOM.setSeed(seed)

    @JvmStatic fun randomInt(): Int = RANDOM.nextInt()

    @JvmStatic fun randomInt(min: Int, max: Int): Int = RANDOM.nextInt(max - min + 1) + min

    @JvmStatic fun randomLong(): Long = RANDOM.nextLong()

    @JvmStatic
    @JvmOverloads
    fun randomFloat(min: Float = 0f, max: Float = 1f): Float {
        val step = RANDOM.nextInt(FLOAT_STEPS + 1)
        if (step == FLOAT_STEPS) return max
        return min + (max - min) * (step.toFloat() / FLOAT_STEPS)
    }

    @JvmStatic fun randomDouble(min: Double, max: Double): Double = if (min >= max) min else RANDOM.nextDouble() * (max - min) + min

    @JvmStatic fun randomBoolean(): Boolean = RANDOM.nextBoolean()

    @JvmStatic fun randomSign(): Int = if (RANDOM.nextBoolean()) 1 else -1

    @JvmStatic fun randomGaussian(mean: Double, standardDeviation: Double): Double = mean + RANDOM.nextGaussian() * standardDeviation

    @JvmStatic fun chance(chance: Float): Boolean = RANDOM.nextFloat() < minOf(chance, 1f)

    @JvmStatic fun <T> randomElement(list: List<T>): T = list[RANDOM.nextInt(list.size)]

    @JvmStatic fun <T> randomElement(vararg array: T): T = array[RANDOM.nextInt(array.size)]

    @JvmStatic fun equal(x: Float, y: Float): Boolean = (y - x).absoluteValue < 1.0E-5f

    @JvmStatic fun equal(x: Double, y: Double): Boolean = (y - x).absoluteValue < EPSILON

    @JvmStatic fun isInView(player: ServerPlayer, target: Entity, fov: Int): Boolean = isInView(player, target.boundingBox.center, fov)

    @JvmStatic fun isInView(player: ServerPlayer, target: BlockPos, fov: Int): Boolean = isInView(player, target.center, fov)

    private fun isInView(player: ServerPlayer, target: Vec3, fov: Int): Boolean {
        val toTarget = target.subtract(player.eyePosition).normalize()
        return toDegrees(acos(toTarget.dot(player.lookAngle.normalize()))) < fov / 2.0
    }

    @JvmStatic fun ticksToTime(ticks: Long): String {
        val totalSecs = ticks / TICKS_PER_SECOND
        val totalDays = ticks / TICKS_PER_DAY

        val secs = totalSecs % 60
        val mins = (totalSecs / 60) % 60
        val hours = (totalSecs / 3600) % 24
        val days = totalDays % 30
        val months = (totalDays / 30) % 12
        val years = totalDays / 360

        return when {
            years > 0 -> "${years}y ${months}m ${days}d ${hours}h ${mins}min ${secs}s"
            months > 0 -> "${months}m ${days}d ${hours}h ${mins}min ${secs}s"
            days > 0 -> "${days}d ${hours}h ${mins}min ${secs}s"
            hours > 0 -> "${hours}h ${mins}min ${secs}s"
            mins > 0 -> "${mins}min ${secs}s"
            else -> "${secs}s"
        }
    }

    @JvmStatic fun ticksToSeconds(ticks: Long): Int = (ticks / TICKS_PER_SECOND).toInt()

    @JvmStatic fun ticksToMinutes(ticks: Long): Double = roundHalfUp(ticks / TICKS_PER_MINUTE.toDouble(), 2)

    @JvmStatic fun ticksToHours(ticks: Long): Double = roundHalfUp(ticks / TICKS_PER_HOUR.toDouble(), 2)

    @JvmStatic fun ticksToDays(ticks: Long): Double = roundHalfUp(ticks / TICKS_PER_DAY.toDouble(), 2)

    @JvmStatic fun ticksToMillis(ticks: Long): Long = ticks * 50L

    @JvmStatic fun secondsToTicks(seconds: Double): Int = round(seconds * TICKS_PER_SECOND)

    @JvmStatic fun minutesToTicks(minutes: Double): Int = round(minutes * TICKS_PER_MINUTE)

    @JvmStatic fun hoursToTicks(hours: Double): Int = round(hours * TICKS_PER_HOUR)

    @JvmStatic fun millisToTicks(millis: Long): Int = toIntExact(millis / 50)

    @JvmStatic fun toSecondsInTicks(value: Double): Int = (value * TICKS_PER_SECOND).toInt()

    @JvmStatic fun toMinutesInTicks(value: Double): Int = (value * TICKS_PER_MINUTE).toInt()

    @JvmStatic fun toHoursInTicks(value: Double): Int = (value * TICKS_PER_HOUR).toInt()

    @JvmStatic fun toDaysInTicks(value: Double): Int = (value * TICKS_PER_DAY).toInt()

    @JvmStatic fun abs(value: Int): Int = value.absoluteValue

    @JvmStatic fun abs(value: Long): Long = value.absoluteValue

    @JvmStatic fun abs(value: Float): Float = value.absoluteValue

    @JvmStatic fun abs(value: Double): Double = value.absoluteValue

    @JvmStatic fun absMax(a: Int, b: Int): Int = max(a.absoluteValue, b.absoluteValue)

    @JvmStatic fun absMax(a: Long, b: Long): Long = max(a.absoluteValue, b.absoluteValue)

    @JvmStatic fun absMax(a: Float, b: Float): Float = max(a.absoluteValue, b.absoluteValue)

    @JvmStatic fun absMax(a: Double, b: Double): Double = max(a.absoluteValue, b.absoluteValue)

    @JvmStatic fun absExact(value: Int): Int = Math.absExact(value)

    @JvmStatic fun absExact(value: Long): Long = Math.absExact(value)

    @JvmStatic fun min(x: Int, y: Int): Int = minOf(x, y)

    @JvmStatic fun min(x: Int, y: Int, z: Int): Int = minOf(x, y, z)

    @JvmStatic fun min(x: Long, y: Long): Long = minOf(x, y)

    @JvmStatic fun min(x: Float, y: Float): Float = minOf(x, y)

    @JvmStatic fun min(x: Double, y: Double): Double = minOf(x, y)

    @JvmStatic fun min(x: Double, y: Double, z: Double): Double = minOf(x, y, z)

    @JvmStatic fun max(x: Int, y: Int): Int = maxOf(x, y)

    @JvmStatic fun max(x: Int, y: Int, z: Int): Int = maxOf(x, y, z)

    @JvmStatic fun max(x: Long, y: Long): Long = maxOf(x, y)

    @JvmStatic fun max(x: Float, y: Float): Float = maxOf(x, y)

    @JvmStatic fun max(x: Double, y: Double): Double = maxOf(x, y)

    @JvmStatic fun max(x: Double, y: Double, z: Double): Double = maxOf(x, y, z)

    @JvmStatic fun clamp(value: Int, min: Int, max: Int): Int = minOf(maxOf(value, min), max)

    @JvmStatic fun clamp(value: Long, min: Long, max: Long): Long = minOf(maxOf(value, min), max)

    @JvmStatic
    @JvmOverloads
    fun clamp(value: Float, min: Float = 0f, max: Float = 1f): Float = if (value < min) min else minOf(value, max)

    @JvmStatic
    @JvmOverloads
    fun clamp(value: Double, min: Double = 0.0, max: Double = 1.0): Double = if (value < min) min else minOf(value, max)

    @JvmStatic fun clampToInt(value: Long, min: Int, max: Int): Int = minOf(max.toLong(), maxOf(value, min.toLong())).toInt()

    @JvmStatic fun floor(value: Float): Int = kotlin.math.floor(value).toInt()

    @JvmStatic fun floor(value: Double): Int = kotlin.math.floor(value).toInt()

    @JvmStatic fun floorLong(value: Double): Long = kotlin.math.floor(value).toLong()

    @JvmStatic fun ceil(value: Float): Int = kotlin.math.ceil(value).toInt()

    @JvmStatic fun ceil(value: Double): Int = kotlin.math.ceil(value).toInt()

    @JvmStatic fun ceilLong(value: Double): Long = kotlin.math.ceil(value).toLong()

    @JvmStatic fun round(value: Double): Int = value.roundToInt()

    @JvmStatic fun rint(value: Double): Double = kotlin.math.round(value)

    @JvmStatic fun roundToward(value: Int, factor: Int): Int = ceilDiv(value, factor) * factor

    @JvmStatic fun roundHalfUp(value: Double, pastDecimal: Int): Double = scaled(value, pastDecimal, RoundingMode.HALF_UP)

    @JvmStatic fun roundHalfDown(value: Double, pastDecimal: Int): Double = scaled(value, pastDecimal, RoundingMode.HALF_DOWN)

    @JvmStatic fun roundHalfEven(value: Double, pastDecimal: Int): Double = scaled(value, pastDecimal, RoundingMode.HALF_EVEN)

    @JvmStatic fun roundAwayFromZero(value: Double, pastDecimal: Int): Double = scaled(value, pastDecimal, RoundingMode.UP)

    @JvmStatic fun roundTowardZero(value: Double, pastDecimal: Int): Double = scaled(value, pastDecimal, RoundingMode.DOWN)

    private fun scaled(value: Double, pastDecimal: Int, mode: RoundingMode): Double = BigDecimal.valueOf(value).setScale(pastDecimal, mode).toDouble()

    @JvmStatic fun frac(value: Float): Float = value - floor(value)

    @JvmStatic fun frac(value: Double): Double = value - floorLong(value)

    @JvmStatic fun snap(value: Double, step: Double): Double = (value / step).roundToInt() * step

    @JvmStatic fun quantize(value: Double, factor: Int): Int = floor(value / factor) * factor

    @JvmStatic fun floorDiv(dividend: Int, divisor: Int): Int = Math.floorDiv(dividend, divisor)

    @JvmStatic fun floorDiv(dividend: Long, divisor: Long): Long = Math.floorDiv(dividend, divisor)

    @JvmStatic fun ceilDiv(dividend: Int, divisor: Int): Int {
        val quotient = dividend / divisor
        if ((dividend xor divisor) >= 0 && quotient * divisor != dividend) return quotient + 1
        return quotient
    }

    @JvmStatic fun ceilDiv(dividend: Long, divisor: Long): Long {
        val quotient = dividend / divisor
        if ((dividend xor divisor) >= 0 && quotient * divisor != dividend) return quotient + 1
        return quotient
    }

    @JvmStatic fun ceilMod(dividend: Int, divisor: Int): Int {
        val remainder = dividend % divisor
        if ((dividend xor divisor) >= 0 && remainder != 0) return remainder - divisor
        return remainder
    }

    @JvmStatic fun ceilMod(dividend: Long, divisor: Long): Long {
        val remainder = dividend % divisor
        if ((dividend xor divisor) >= 0 && remainder != 0L) return remainder - divisor
        return remainder
    }

    @JvmStatic fun mod(dividend: Int, divisor: Int): Int = Math.floorMod(dividend, divisor)

    @JvmStatic fun mod(dividend: Long, divisor: Long): Long = Math.floorMod(dividend, divisor)

    @JvmStatic fun mod(dividend: Float, divisor: Float): Float = (dividend % divisor + divisor) % divisor

    @JvmStatic fun mod(dividend: Double, divisor: Double): Double = (dividend % divisor + divisor) % divisor

    @JvmStatic fun isOdd(value: Int): Boolean = !isEven(value)

    @JvmStatic fun isOdd(value: Long): Boolean = !isEven(value)

    @JvmStatic fun isEven(value: Int): Boolean = (value and 1) == 0

    @JvmStatic fun isEven(value: Long): Boolean = (value and 1L) == 0L

    @JvmStatic fun isMultipleOf(value: Int, divisor: Int): Boolean = value % divisor == 0

    @JvmStatic fun isMultipleOf(value: Float, divisor: Float): Boolean = value % divisor == 0f

    @JvmStatic fun sign(value: Float): Float = if (value < 0) -1f else 1f

    @JvmStatic fun sign(value: Double): Double = if (value < 0) -1.0 else 1.0

    @JvmStatic fun addExact(x: Int, y: Int): Int = Math.addExact(x, y)

    @JvmStatic fun addExact(x: Long, y: Long): Long = Math.addExact(x, y)

    @JvmStatic fun subtractExact(x: Int, y: Int): Int = Math.subtractExact(x, y)

    @JvmStatic fun subtractExact(x: Long, y: Long): Long = Math.subtractExact(x, y)

    @JvmStatic fun multiplyExact(x: Int, y: Int): Int = Math.multiplyExact(x, y)

    @JvmStatic fun multiplyExact(x: Long, y: Long): Long = Math.multiplyExact(x, y)

    @JvmStatic fun toIntExact(value: Long): Int = Math.toIntExact(value)

    @JvmStatic fun pow(value: Double, powerOf: Double): Double = value.pow(powerOf)

    @JvmStatic fun sqr(value: Int): Int = value * value

    @JvmStatic fun sqr(value: Long): Long = value * value

    @JvmStatic fun sqr(value: Float): Float = value * value

    @JvmStatic fun sqr(value: Double): Double = value * value

    @JvmStatic fun cube(value: Double): Double = value * value * value

    @JvmStatic fun sqrt(value: Double): Double = kotlin.math.sqrt(value) // Square root

    @JvmStatic fun cbrt(value: Double): Double = kotlin.math.cbrt(value) // Cube root

    @JvmStatic fun nrt(value: Double, degree: Int): Double {
        require(degree != 0) { "degree must not be 0" }
        if (value < 0 && degree % 2 == 0) return Double.NaN
        return value.absoluteValue.pow(1.0 / degree).withSign(value)
    }

    @JvmStatic fun invSqrt(value: Float): Float = 1f / sqrt(value)

    @JvmStatic fun invSqrt(value: Double): Double = 1.0 / kotlin.math.sqrt(value)

    @JvmStatic fun fastInvCubeRoot(value: Float): Float {
        var y = Float.fromBits(1419967116 - value.toRawBits() / 3)
        y = 0.6666667f * y + 1f / (3f * y * y * value)
        return 0.6666667f * y + 1f / (3f * y * y * value)
    }

    @JvmStatic fun exp(value: Double): Double = kotlin.math.exp(value)

    @JvmStatic fun expm1(value: Double): Double = kotlin.math.expm1(value)

    @JvmStatic fun log(value: Double): Double = ln(value)

    @JvmStatic fun log1p(value: Double): Double = ln1p(value)

    @JvmStatic fun log10(value: Double): Double = kotlin.math.log10(value)

    @JvmStatic fun log2(value: Double): Double = kotlin.math.log2(value)

    @JvmStatic fun floorLog2(value: Int): Int = 31 - Integer.numberOfLeadingZeros(value)

    @JvmStatic fun ceilLog2(value: Int): Int = if (value <= 1) 0 else 32 - Integer.numberOfLeadingZeros(value - 1)

    @JvmStatic fun logBase(value: Double, base: Double): Double = ln(value) / ln(base)

    @JvmStatic fun hypot(x: Double, y: Double): Double = kotlin.math.hypot(x, y)

    @JvmStatic fun fma(factor: Double, multiplier: Double, addend: Double): Double = Math.fma(factor, multiplier, addend)

    @JvmStatic fun copySign(magnitude: Double, sign: Double): Double = magnitude.withSign(sign)

    @JvmStatic fun ulp(value: Double): Double = value.ulp

    @JvmStatic fun nextUp(value: Double): Double = value.nextUp()

    @JvmStatic fun nextDown(value: Double): Double = value.nextDown()

    @JvmStatic fun sin(radians: Double): Float = SIN[((radians * 10430.378350470453).toLong() and 65535L).toInt()]

    @JvmStatic fun cos(radians: Double): Float = SIN[((radians * 10430.378350470453 + 16384.0).toLong() and 65535L).toInt()]

    @JvmStatic fun tan(radians: Double): Double = kotlin.math.tan(radians)

    @JvmStatic fun asin(value: Double): Double = kotlin.math.asin(clamp(value, -1.0, 1.0))

    @JvmStatic fun acos(value: Double): Double = kotlin.math.acos(clamp(value, -1.0, 1.0))

    @JvmStatic fun atan(value: Double): Double = kotlin.math.atan(value)

    @JvmStatic fun atan2(y: Double, x: Double): Double = kotlin.math.atan2(y, x)

    @JvmStatic fun sinh(value: Double): Double = kotlin.math.sinh(value)

    @JvmStatic fun cosh(value: Double): Double = kotlin.math.cosh(value)

    @JvmStatic fun tanh(value: Double): Double = kotlin.math.tanh(value)

    @JvmStatic fun sinDeg(degrees: Double): Float = sin(toRadians(degrees))

    @JvmStatic fun cosDeg(degrees: Double): Float = cos(toRadians(degrees))

    @JvmStatic fun tanDeg(degrees: Double): Double = tan(toRadians(degrees))

    @JvmStatic fun toRadians(degrees: Float): Float = (degrees * DEG_TO_RAD).toFloat()

    @JvmStatic fun toRadians(degrees: Double): Double = degrees * DEG_TO_RAD

    @JvmStatic fun toDegrees(radians: Float): Float = (radians * RAD_TO_DEG).toFloat()

    @JvmStatic fun toDegrees(radians: Double): Double = radians * RAD_TO_DEG

    @JvmStatic fun wrap(value: Int, start: Int, end: Int): Int = Math.floorMod(value - start, end - start) + start

    @JvmStatic fun wrap(value: Long, start: Long, end: Long): Long = Math.floorMod(value - start, end - start) + start

    @JvmStatic fun wrap(value: Double, start: Double, end: Double): Double {
        val range = end - start
        val offset = value - start
        return offset - kotlin.math.floor(offset / range) * range + start
    }

    @JvmStatic fun wrapDegrees(degrees: Int): Int {
        val angle = degrees % 360
        return if (angle >= 180) angle - 360 else if (angle < -180) angle + 360 else angle
    }

    @JvmStatic fun wrapDegrees(degrees: Float): Float {
        val angle = degrees % 360f
        return if (angle >= 180f) angle - 360f else if (angle < -180f) angle + 360f else angle
    }

    @JvmStatic fun wrapDegrees(degrees: Double): Double {
        val angle = degrees % 360.0
        return if (angle >= 180.0) angle - 360.0 else if (angle < -180.0) angle + 360.0 else angle
    }

    @JvmStatic fun wrapRadians(radians: Double): Double = wrap(radians, -PI, PI)

    @JvmStatic fun wrapDegreeDifference(startDegree: Float, endDegree: Float): Float = wrapDegrees(endDegree - startDegree)

    @JvmStatic fun wrapDegreeDifference(startDegree: Double, endDegree: Double): Double = wrapDegrees(endDegree - startDegree)

    @JvmStatic fun wrapDegreeDifferenceAbs(startDegree: Float, endDegree: Float): Float = abs(wrapDegreeDifference(startDegree, endDegree))

    @JvmStatic fun rotateIfNecessary(baseDegreeAngle: Float, targetDegreeAngle: Float, maxDegreeAngleDiff: Float): Float = targetDegreeAngle - clamp(wrapDegreeDifference(baseDegreeAngle, targetDegreeAngle), -maxDegreeAngleDiff, maxDegreeAngleDiff)

    @JvmStatic fun packDegrees(degreeAngle: Float): Byte = floor(degreeAngle * 256f / 360f).toByte()

    @JvmStatic fun unpackDegrees(rotation: Byte): Float = rotation * 360 / 256f

    @JvmStatic fun approachDegrees(degreeAngle: Float, degreeLimit: Float, stepSize: Float): Float = moveTowards(degreeAngle, degreeAngle + wrapDegreeDifference(degreeAngle, degreeLimit), stepSize)

    @JvmStatic fun triangleWave(input: Float, period: Float): Float = (abs(input % period - period * 0.5f) - period * 0.25f) / (period * 0.25f)

    @JvmStatic fun lerp(start: Float, end: Float, delta: Float): Float = start + delta * (end - start)

    @JvmStatic fun lerp(start: Double, end: Double, delta: Double): Double = start + delta * (end - start)

    @JvmStatic fun lerpInt(start: Int, end: Int, delta: Float): Int = start + floor(delta * (end - start))

    @JvmStatic fun lerpDiscrete(start: Int, end: Int, delta: Float): Int = start + floor(delta * (end - start - 1)) + (if (delta > 0f) 1 else 0)

    @JvmStatic fun lerpDegreeAngle(startDegree: Float, endDegree: Float, delta: Float): Float = startDegree + wrapDegrees(endDegree - startDegree) * delta

    @JvmStatic fun lerpDegreeAngle(startDegree: Double, endDegree: Double, delta: Double): Double = startDegree + wrapDegrees(endDegree - startDegree) * delta

    @JvmStatic fun lerpRadianAngle(start: Float, end: Float, delta: Float): Float {
        var difference = end - start
        while (difference < -PI.toFloat()) difference += TWO_PI.toFloat()
        while (difference >= PI.toFloat()) difference -= TWO_PI.toFloat()
        return start + delta * difference
    }

    @JvmStatic fun clampedLerp(start: Float, end: Float, delta: Float): Float = if (delta < 0f) start else if (delta > 1f) end else lerp(start, end, delta)

    @JvmStatic fun clampedLerp(start: Double, end: Double, delta: Double): Double = if (delta < 0.0) start else if (delta > 1.0) end else lerp(start, end, delta)

    @JvmStatic fun bilerp(firstDelta: Double, secondDelta: Double, firstStart: Double, firstEnd: Double, secondStart: Double, secondEnd: Double): Double = lerp(lerp(firstStart, firstEnd, firstDelta), lerp(secondStart, secondEnd, firstDelta), secondDelta)

    @JvmStatic fun trilerp(
        firstDelta: Double, secondDelta: Double, thirdDelta: Double,
        firstStart: Double, firstEnd: Double, secondStart: Double, secondEnd: Double,
        thirdStart: Double, thirdEnd: Double, fourthStart: Double, fourthEnd: Double
    ): Double = lerp(
        bilerp(firstDelta, secondDelta, firstStart, firstEnd, secondStart, secondEnd),
        bilerp(firstDelta, secondDelta, thirdStart, thirdEnd, fourthStart, fourthEnd),
        thirdDelta
    )

    @JvmStatic fun inverseLerp(start: Float, end: Float, value: Float): Float = if (start == end) 0f else (value - start) / (end - start)

    @JvmStatic fun inverseLerp(start: Double, end: Double, value: Double): Double = if (start == end) 0.0 else (value - start) / (end - start)

    @JvmStatic fun catmullRom(delta: Float, firstPoint: Float, secondPoint: Float, thirdPoint: Float, fourthPoint: Float): Float =
        0.5f * (2f * secondPoint + (thirdPoint - firstPoint) * delta + (2f * firstPoint - 5f * secondPoint + 4f * thirdPoint - fourthPoint) * delta * delta + (3f * secondPoint - firstPoint - 3f * thirdPoint + fourthPoint) * delta * delta * delta)

    @JvmStatic fun remap(value: Float, inputMin: Float, inputMax: Float, outputMin: Float, outputMax: Float): Float = lerp(outputMin, outputMax, inverseLerp(inputMin, inputMax, value))

    @JvmStatic fun remap(value: Double, inputMin: Double, inputMax: Double, outputMin: Double, outputMax: Double): Double = lerp(outputMin, outputMax, inverseLerp(inputMin, inputMax, value))

    @JvmStatic fun clampedRemap(value: Float, inputMin: Float, inputMax: Float, outputMin: Float, outputMax: Float): Float = clampedLerp(outputMin, outputMax, inverseLerp(inputMin, inputMax, value))

    @JvmStatic fun clampedRemap(value: Double, inputMin: Double, inputMax: Double, outputMin: Double, outputMax: Double): Double = clampedLerp(outputMin, outputMax, inverseLerp(inputMin, inputMax, value))

    @JvmStatic fun percent(value: Double, total: Double): Double = if (total == 0.0) 0.0 else (value / total) * 100.0

    @JvmStatic fun smoothStep(lowerEdge: Double, upperEdge: Double, value: Double): Double {
        val progress = clamp(inverseLerp(lowerEdge, upperEdge, value))
        return progress * progress * (3.0 - 2.0 * progress)
    }

    @JvmStatic fun smootherStep(lowerEdge: Double, upperEdge: Double, value: Double): Double {
        val progress = clamp(inverseLerp(lowerEdge, upperEdge, value))
        return progress * progress * progress * (progress * (progress * 6.0 - 15.0) + 10.0)
    }

    @JvmStatic fun smootherStepDerivative(value: Double): Double = 30.0 * value * value * (value - 1.0) * (value - 1.0)

    @JvmStatic fun easeInQuad(progress: Double): Double = progress * progress

    @JvmStatic fun easeOutQuad(progress: Double): Double = 1.0 - sqr(1.0 - progress)

    @JvmStatic fun easeInOutQuad(progress: Double): Double = if (progress < 0.5) 2.0 * progress * progress else 1.0 - sqr(-2.0 * progress + 2.0) / 2.0

    @JvmStatic fun easeInCubic(progress: Double): Double = cube(progress)

    @JvmStatic fun easeOutCubic(progress: Double): Double = 1.0 - cube(1.0 - progress)

    @JvmStatic fun easeInOutCubic(progress: Double): Double = if (progress < 0.5) 4.0 * cube(progress) else 1.0 - cube(-2.0 * progress + 2.0) / 2.0

    @JvmStatic fun moveTowards(current: Float, target: Float, delta: Float): Float = if ((target - current).absoluteValue <= delta.absoluteValue) target else current + sign(target - current) * delta.absoluteValue

    @JvmStatic fun moveTowards(current: Double, target: Double, delta: Double): Double = if ((target - current).absoluteValue <= delta.absoluteValue) target else current + sign(target - current) * delta.absoluteValue

    @JvmStatic fun moveClampTowards(current: Float, target: Float, delta: Float, min: Float, max: Float): Float = clamp(moveTowards(current, target, delta), min, max)

    @JvmStatic fun moveClampTowards(current: Double, target: Double, delta: Double, min: Double, max: Double): Double = clamp(moveTowards(current, target, delta), min, max)

    @JvmStatic fun isInRange(value: Double, start: Double, end: Double): Boolean = value in start..end

    @JvmStatic fun isWithinLine(point: Double, start: Double, size: Double): Boolean = point >= start && point < start + size

    @JvmStatic fun isWithinBox(pointX: Double, pointY: Double, startX: Double, startY: Double, width: Double, height: Double): Boolean = isWithinLine(pointX, startX, width) && isWithinLine(pointY, startY, height)

    @JvmStatic fun tolerance(x: Double, y: Double, tolerance: Double): Boolean = (x - y).absoluteValue < tolerance

    @JvmStatic fun tolerance(x: Double, y: Double, z: Double, tolerance: Double): Boolean = max(x, y, z) - min(x, y, z) < tolerance

    @JvmStatic fun approx(x: Double, y: Double): Boolean = equal(x, y)

    @JvmStatic fun isFinite(value: Double): Boolean = value.isFinite()

    @JvmStatic fun lengthSqrd(x: Float, y: Float, z: Float): Float = x * x + y * y + z * z

    @JvmStatic fun lengthSqrd(xDistance: Double, yDistance: Double): Double = xDistance * xDistance + yDistance * yDistance

    @JvmStatic fun lengthSqrd(xDistance: Double, yDistance: Double, zDistance: Double): Double = xDistance * xDistance + yDistance * yDistance + zDistance * zDistance

    @JvmStatic fun length(x: Float, y: Float): Float = sqrt(x * x + y * y)

    @JvmStatic fun length(xDistance: Double, yDistance: Double): Double = sqrt(lengthSqrd(xDistance, yDistance))

    @JvmStatic fun length(xDistance: Double, yDistance: Double, zDistance: Double): Double = sqrt(lengthSqrd(xDistance, yDistance, zDistance))

    @JvmStatic fun distanceSqrd(startX: Double, startY: Double, endX: Double, endY: Double): Double = lengthSqrd(endX - startX, endY - startY)

    @JvmStatic fun distanceSqrd(startX: Double, startY: Double, startZ: Double, endX: Double, endY: Double, endZ: Double): Double = lengthSqrd(endX - startX, endY - startY, endZ - startZ)

    @JvmStatic fun distance(startX: Double, startY: Double, endX: Double, endY: Double): Double = length(endX - startX, endY - startY)

    @JvmStatic fun distance(startX: Double, startY: Double, startZ: Double, endX: Double, endY: Double, endZ: Double): Double = length(endX - startX, endY - startY, endZ - startZ)

    @JvmStatic fun chessboardDistance(startX: Int, startZ: Int, endX: Int, endZ: Int): Int = absMax(endX - startX, endZ - startZ)

    @JvmStatic fun manhattan(startX: Double, startY: Double, endX: Double, endY: Double): Double = (endX - startX).absoluteValue + (endY - startY).absoluteValue

    @JvmStatic fun manhattan(startX: Double, startY: Double, startZ: Double, endX: Double, endY: Double, endZ: Double): Double = (endX - startX).absoluteValue + (endY - startY).absoluteValue + (endZ - startZ).absoluteValue

    @JvmStatic fun dot(firstX: Double, firstY: Double, secondX: Double, secondY: Double): Double = firstX * secondX + firstY * secondY

    @JvmStatic fun dot(firstX: Double, firstY: Double, firstZ: Double, secondX: Double, secondY: Double, secondZ: Double): Double = firstX * secondX + firstY * secondY + firstZ * secondZ

    @JvmStatic fun circleArea(radius: Double): Double = PI * sqr(radius)

    @JvmStatic fun circleCircumference(radius: Double): Double = TWO_PI * radius

    @JvmStatic fun sphereVolume(radius: Double): Double = (4.0 / 3.0) * PI * cube(radius)

    @JvmStatic fun center(startPos: Int, size: Int, maxSize: Int): Float = startPos + ((size / 2f) - (maxSize / 2f)).absoluteValue

    @JvmStatic fun center(size: Int, maxSize: Int): Float = center(0, size, maxSize)

    @JvmStatic fun gcd(x: Long, y: Long): Long {
        var a = x.absoluteValue
        var b = y.absoluteValue
        while (b != 0L) {
            val remainder = a % b
            a = b
            b = remainder
        }
        return a
    }

    @JvmStatic fun lcm(x: Long, y: Long): Long {
        if (x == 0L || y == 0L) return 0L
        return (x / gcd(x, y) * y).absoluteValue
    }

    @JvmStatic fun isPrime(value: Long): Boolean {
        if (value < 2) return false
        if (value < 4) return true
        if (value % 2 == 0L || value % 3 == 0L) return false
        var divisor = 5L
        while (divisor * divisor <= value) {
            if (value % divisor == 0L || value % (divisor + 2) == 0L) return false
            divisor += 6
        }
        return true
    }

    @JvmStatic fun factorial(value: Int): Long {
        require(value in 0..20) { "value must be 0..20" }
        var result = 1L
        for (factor in 2..value) result *= factor
        return result
    }

    @JvmStatic fun fibonacci(position: Int): Long {
        require(position in 0..92) { "position must be 0..92" }
        var previous = 0L
        var current = 1L
        repeat(position) {
            val next = previous + current
            previous = current
            current = next
        }
        return previous
    }

    @JvmStatic fun binomial(total: Int, chosen: Int): Long {
        if (chosen !in 0..total) return 0
        val k = minOf(chosen, total - chosen)
        var result = 1L
        for (index in 1..k) result = result * (total - k + index) / index
        return result
    }

    @JvmStatic fun isPowerOfTwo(value: Int): Boolean = value != 0 && (value and (value - 1)) == 0

    @JvmStatic fun nextPowerOfTwo(value: Int): Int {
        var result = value - 1
        result = result or (result shr 1)
        result = result or (result shr 2)
        result = result or (result shr 4)
        result = result or (result shr 8)
        result = result or (result shr 16)
        return result + 1
    }

    @JvmStatic fun smallestSquareSide(itemCount: Int): Int {
        require(itemCount >= 0) { "itemCount must be greater than or equal to zero" }
        return ceil(sqrt(itemCount.toDouble()))
    }

    @JvmStatic fun digitCount(value: Long): Int = value.toString().trimStart('-').length

    @JvmStatic fun parseInt(value: String, defaultValue: Int): Int = value.toIntOrNull() ?: defaultValue

    @JvmStatic fun hash(value: Int): Int {
        var mixed = value xor (value ushr 16)
        mixed *= -2048144789
        mixed = mixed xor (mixed ushr 13)
        mixed *= -1028477387
        return mixed xor (mixed ushr 16)
    }

    @JvmStatic fun binarySearch(min: Int, max: Int, isTargetBeforeOrAt: IntPredicate): Int {
        var from = min
        var length = max - min
        while (length > 0) {
            val half = length / 2
            val middle = from + half
            if (isTargetBeforeOrAt.test(middle)) {
                length = half
            } else {
                from = middle + 1
                length -= half + 1
            }
        }
        return from
    }

    @JvmStatic fun largest(vararg numbers: Int): Int = numbers.maxOrNull() ?: MIN_INT

    @JvmStatic fun largest(vararg numbers: Double): Double = numbers.maxOrNull() ?: NEG_INFINITY

    @JvmStatic fun smallest(vararg numbers: Int): Int = numbers.minOrNull() ?: MAX_INT

    @JvmStatic fun smallest(vararg numbers: Double): Double = numbers.minOrNull() ?: POS_INFINITY

    @JvmStatic fun sum(vararg numbers: Double): Double = numbers.sum()

    @JvmStatic fun product(vararg numbers: Double): Double = numbers.fold(1.0) { total, number -> total * number }

    @JvmStatic fun avg(vararg numbers: Double): Double = if (numbers.isEmpty()) 0.0 else numbers.average()

    @JvmStatic fun med(vararg numbers: Double): Double {
        if (numbers.isEmpty()) return 0.0
        val sorted = numbers.sortedArray()
        val middle = sorted.size / 2
        return if (sorted.size % 2 == 0) (sorted[middle - 1] + sorted[middle]) / 2.0 else sorted[middle]
    }

    @JvmStatic fun variance(vararg numbers: Double): Double {
        if (numbers.isEmpty()) return 0.0
        val average = numbers.average()
        return numbers.sumOf { sqr(it - average) } / numbers.size
    }

    @JvmStatic fun standardDeviation(vararg numbers: Double): Double = sqrt(variance(*numbers))
}