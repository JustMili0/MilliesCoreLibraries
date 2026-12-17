package net.justmili.mcl.v0.common.util.dfu

import com.mojang.datafixers.util.Either
import java.util.*
import java.util.function.Consumer
import java.util.function.Function

/**
 * A three-choice [Either].
 */
@Suppress("unused")
@ConsistentCopyVisibility
data class Either3<L, M, R> private constructor(private val either: Either<L, Either<M, R>>) {

    /**
     * Applies the function matching the present side and returns its result.
     */
    fun <T> map(l: Function<in L, out T>, m: Function<in M, out T>, r: Function<in R, out T>): T =
        either.map<T>({ l.apply(it) }, { rest -> rest.map<T>({ m.apply(it) }, { r.apply(it) }) })

    /**
     * Transforms whichever side is present, keeping it on the same side.
     */
    fun <L2, M2, R2> mapAll(l: Function<in L, out L2>, m: Function<in M, out M2>, r: Function<in R, out R2>): Either3<L2, M2, R2> =
        map({ left(l.apply(it)) }, { middle(m.apply(it)) }, { right(r.apply(it)) })

    fun <T> mapLeft(l: Function<in L, out T>): Either3<T, M, R> = mapAll(l, Function.identity<M>(), Function.identity<R>())

    fun <T> mapMiddle(m: Function<in M, out T>): Either3<L, T, R> = mapAll(Function.identity<L>(), m, Function.identity<R>())

    fun <T> mapRight(r: Function<in R, out T>): Either3<L, M, T> = mapAll(Function.identity<L>(), Function.identity<M>(), r)

    /**
     * Replaces a left value with the result of [function], leaving middle and right as they are.
     */
    fun <L2> flatMap(function: Function<in L, out Either3<L2, M, R>>): Either3<L2, M, R> =
        map(function, { middle(it) }, { right(it) })

    fun ifLeft(consumer: Consumer<in L>): Either3<L, M, R> {
        left().ifPresent(consumer)
        return this
    }

    fun ifMiddle(consumer: Consumer<in M>): Either3<L, M, R> {
        middle().ifPresent(consumer)
        return this
    }

    fun ifRight(consumer: Consumer<in R>): Either3<L, M, R> {
        right().ifPresent(consumer)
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
        fun <L, M, R> left(value: L): Either3<L, M, R> = Either3(Either.left<L, Either<M, R>>(value))

        @JvmStatic
        fun <L, M, R> middle(value: M): Either3<L, M, R> = Either3(Either.right<L, Either<M, R>>(Either.left<M, R>(value)))

        @JvmStatic
        fun <L, M, R> right(value: R): Either3<L, M, R> = Either3(Either.right<L, Either<M, R>>(Either.right<M, R>(value)))

        /**
         * Gets the value out of an [Either3] whose sides all share a type.
         */
        @JvmStatic
        fun <U> unwrap(either: Either3<out U, out U, out U>): U = either.map({ it }, { it }, { it })
    }
}