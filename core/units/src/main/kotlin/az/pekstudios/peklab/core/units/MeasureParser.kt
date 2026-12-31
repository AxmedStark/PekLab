package az.pekstudios.peklab.core.units

import java.math.BigDecimal

/**
 * Reads a value as people write it: `4700`, `4.7k`, `4k7` and `4.7 kΩ` are the same.
 * Null when the text is not clearly a value of this [unit].
 */
fun parseMeasure(text: String, unit: MeasureUnit): Measure? {
    val clean = text.replace('\u00A0', ' ').replace('\u202F', ' ').trim()
    if (clean.length > LONGEST_TEXT) return null
    return readWithDot(clean, unit) ?: readWithLetter(clean, unit)
}

/** `4.7k`, `4,7 kΩ`, `4700` */
private fun readWithDot(text: String, unit: MeasureUnit): Measure? =
    WITH_DOT.matchEntire(text)?.groupValues?.let { found ->
        val whole = found[1]
        val fraction = found[3]
        val size = unit.sizeOf(ending = found[4])
        val unclear = found[2] == "," && mayBeThousands(whole, fraction)
        if (size == null || unclear) null else measure(whole, fraction, size, unit)
    }

/** `4k7`, `4R7`, `3V3`, `4n7F` */
private fun readWithLetter(text: String, unit: MeasureUnit): Measure? =
    WITH_LETTER.matchEntire(text)?.groupValues?.let { found ->
        val size = unit.sizeOf(ending = found[2])
        val ending = found[4]
        val otherUnit = ending.isNotEmpty() && !unit.isWritten(ending)
        if (size == null || otherUnit) null else measure(whole = found[1], fraction = found[3], size, unit)
    }

private fun measure(whole: String, fraction: String, size: Size, unit: MeasureUnit): Measure? {
    if (whole.isEmpty() && fraction.isEmpty()) return null
    val number = BigDecimal("${whole.ifEmpty { "0" }}.${fraction.ifEmpty { "0" }}")
    return Measure(number.scaleByPowerOfTen(size.power), unit)
}

/** `4,700` is 4.7 for some people and 4700 for others. A wrong guess would be 1000 times off. */
private fun mayBeThousands(whole: String, fraction: String): Boolean =
    fraction.length == 3 && whole.length in 1..3 && !whole.startsWith('0')

/** The size in `k`, `kΩ` or `Ω`. */
private fun MeasureUnit.sizeOf(ending: String): Size? {
    val name = names().firstOrNull { ending.endsWith(it, ignoreCase = true) }.orEmpty()
    val letter = ending.dropLast(name.length).trim()
    return sizes.firstOrNull { it.isWritten(letter) }
        // 16mhz: no part has a frequency in thousandths of a hertz.
        ?: Size.MEGA.takeIf { this == MeasureUnit.HERTZ && letter == Size.MILLI.symbol }
}

private fun MeasureUnit.isWritten(text: String): Boolean = names().any { it.equals(text, ignoreCase = true) }

private fun MeasureUnit.names(): List<String> = otherNames + symbol

/** Longer than any real value. Keeps a pasted text from becoming a huge number. */
private const val LONGEST_TEXT = 32

// [0-9] and not \d, which on Android also takes digits of other scripts.
private val WITH_DOT = Regex("([0-9]*)(?:([.,])([0-9]+))? *([^0-9.,]*)")
private val WITH_LETTER = Regex("([0-9]*)([^0-9., ]+)([0-9]+) *([^0-9., ]*)")
