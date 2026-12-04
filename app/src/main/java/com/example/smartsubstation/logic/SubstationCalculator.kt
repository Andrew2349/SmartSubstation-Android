
package com.example.smartsubstation.logic

/**
 * Клас для виконання розрахунків параметрів електричної підстанції.
 */
object SubstationCalculator {

    /**
     * Розрахунок активної потужності:
     * P = U * I * cos(phi) / 1000
     *
     * U — напруга (В)
     * I — струм (А)
     * cosPhi — коефіцієнт потужності
     */
    fun calculatePower(
        voltage: Double,
        current: Double,
        cosPhi: Double
    ): Double {
        return voltage * current * cosPhi / 1000
    }

    /**
     * Визначення рівня навантаження трансформатора у відсотках.
     */
    fun calculateLoad(
        current: Double,
        ratedCurrent: Double
    ): Double {
        if (ratedCurrent <= 0) return 0.0

        return (current / ratedCurrent) * 100
    }
}
