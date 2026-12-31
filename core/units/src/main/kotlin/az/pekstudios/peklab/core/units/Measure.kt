package az.pekstudios.peklab.core.units

import java.math.BigDecimal

/** An exact value with its unit. [value] is in the unit itself: 4.7 kΩ is 4700. */
class Measure(value: BigDecimal, val unit: MeasureUnit) {

    /** Without zeros at the end, so that equal values are equal objects. */
    val value: BigDecimal = if (value.signum() == 0) BigDecimal.ZERO else value.stripTrailingZeros()

    override fun equals(other: Any?): Boolean = other is Measure && value == other.value && unit == other.unit

    override fun hashCode(): Int = 31 * value.hashCode() + unit.hashCode()

    /** As people write it: 4.7 kΩ. [parseMeasure] reads it back. */
    override fun toString(): String {
        val size = if (value.signum() == 0) Size.ONE else fittingSize()
        val number = value.scaleByPowerOfTen(-size.power).stripTrailingZeros().toPlainString()
        return "$number ${size.symbol}${unit.symbol}"
    }

    /** The biggest size that leaves at least 1 before the dot. */
    private fun fittingSize(): Size {
        val sizes = unit.shownSizes.sortedBy { it.power }
        return sizes.lastOrNull { value.abs() >= BigDecimal.ONE.scaleByPowerOfTen(it.power) } ?: sizes.first()
    }
}
