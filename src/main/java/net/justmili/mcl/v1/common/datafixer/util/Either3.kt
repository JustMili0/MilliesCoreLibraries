package net.justmili.mcl.v1.common.datafixer.util

import com.mojang.datafixers.util.Either
import java.util.*
import java.util.function.Consumer
import java.util.function.Function

/**
 * A three-choice [Either].
 */
@Suppress("unused")
@ConsistentCopyVisibility
data class Either3<L : Any, M : Any, R : Any> private constructor(private val either: Either<L, Either<M, R>>) {

    /**
     * Applies the function matching the present side and returns its result.
     */
    fun <T> map(l: Function<in L, out T>, m: Function<in M, out T>, r: Function<in R, out T>): T = either.map(l) { rest -> rest.map(m, r) }

    /**
     * Transforms whichever side is present, keeping it on the same side.
     */
    fun <L2 : Any, M2 : Any, R2 : Any> mapAll(l: Function<in L, out L2>, m: Function<in M, out M2>, r: Function<in R, out R2>): Either3<L2, M2, R2> = Either3(either.mapBoth(l) { rest -> rest.mapBoth(m, r) })

    fun <T : Any> mapLeft(l: Function<in L, out T>): Either3<T, M, R> = mapAll(l, Function.identity(), Function.identity())

    fun <T : Any> mapMiddle(m: Function<in M, out T>): Either3<L, T, R> = mapAll(Function.identity(), m, Function.identity())

    fun <T : Any> mapRight(r: Function<in R, out T>): Either3<L, M, T> = mapAll(Function.identity(), Function.identity(), r)

    /**
     * Replaces a left value with the result of [function], leaving middle and right as they are.
     */
    fun <L2 : Any> flatMap(function: Function<in L, out Either3<L2, M, R>>): Either3<L2, M, R> = map<Either3<L2, M, R>>(function, { middle(it) }, { right(it) })

    fun ifLeft(consumer: Consumer<in L>): Either3<L, M, R> {
        either.ifLeft(consumer)
        return this
    }

    fun ifMiddle(consumer: Consumer<in M>): Either3<L, M, R> {
        either.ifRight { it.ifLeft(consumer) }
        return this
    }

    fun ifRight(consumer: Consumer<in R>): Either3<L, M, R> {
        either.ifRight { it.ifRight(consumer) }
        return this
    }

    fun left(): Optional<L> = either.left()

    fun middle(): Optional<M> = either.right().flatMap { it.left() }

    fun right(): Optional<R> = either.right().flatMap { it.right() }

    /**
     * Returns the left value, or throws if this is a middle or right.
     */
    fun orThrow(): L = map({ it }, { fail(it) }, { fail(it) })

    private fun fail(value: Any?): Nothing {
        if (value is Throwable) throw RuntimeException(value)
        throw RuntimeException(value.toString())
    }

    override fun toString(): String = map({ "Left[$it]" }, { "Middle[$it]" }, { "Right[$it]" })

    companion object {

        @JvmStatic
        fun <L : Any, M : Any, R : Any> left(value: L): Either3<L, M, R> = Either3(Either.left(value))

        @JvmStatic
        fun <L : Any, M : Any, R : Any> middle(value: M): Either3<L, M, R> = Either3(Either.right(Either.left(value)))

        @JvmStatic
        fun <L : Any, M : Any, R : Any> right(value: R): Either3<L, M, R> = Either3(Either.right(Either.right(value)))

        /**
         * Gets the value out of an [Either3] whose sides all share a type.
         */
        @JvmStatic
        fun <U : Any> unwrap(either: Either3<out U, out U, out U>): U = either.map({ it }, { it }, { it })
    }
}