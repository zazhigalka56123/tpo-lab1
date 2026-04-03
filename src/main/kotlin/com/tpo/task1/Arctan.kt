package com.tpo.task1

import kotlin.math.abs


//arctan(x) = x - x³/3 + x⁵/5 - x⁷/7 + ... = Σ (-1)^n · x^(2n+1) / (2n+1)
fun arctanByTaylorSeries(
    x: Double,
    epsilon: Double = DEFAULT_EPSILON
): Double {
    require(!x.isNaN()) { "x is NaN" }
    require(abs(x) <= 1) { "|x| должен быть <= 1" }
    require(epsilon > 0) { "epsilon должен быть положительным" }

    var result = 0.0
    var powerOfX = x

    for (n in 0 until DEFAULT_MAX_TERMS) {
        val denominator = 2 * n + 1
        val term = powerOfX / denominator

        result += if (n % 2 == 0) term else -term

        if (abs(term) < epsilon) break

        powerOfX *= x * x
    }

    return result
}

private const val DEFAULT_MAX_TERMS = 1000
private const val DEFAULT_EPSILON = 1e-10