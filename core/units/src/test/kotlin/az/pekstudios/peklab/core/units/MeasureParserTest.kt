package az.pekstudios.peklab.core.units

import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import java.math.BigDecimal

class MeasureParserTest {

    @Test
    fun `different ways to write a value give the same value`() {
        listOf("4700", "4.7k", "4,7k", "4k7", "4K7", "4.7 kΩ", "4.7 k\u2126", "4.7kohm", "4.70 kOhms", "4k7Ω", " 4k7 ")
            .forEach { assertParsed(it, MeasureUnit.OHM, "4700") }
    }

    @Test
    fun `a letter can stand in the place of the dot`() {
        assertParsed("4R7", MeasureUnit.OHM, "4.7")
        assertParsed("0R22", MeasureUnit.OHM, "0.22")
        assertParsed("R47", MeasureUnit.OHM, "0.47")
        assertParsed("2M2", MeasureUnit.OHM, "2200000")
        assertParsed("3V3", MeasureUnit.VOLT, "3.3")
        assertParsed("4n7", MeasureUnit.FARAD, "0.0000000047")
        assertParsed("4n7F", MeasureUnit.FARAD, "0.0000000047")
    }

    @Test
    fun `micro can be written with u and with both signs that look the same`() {
        listOf("10u", "10uF", "10\u00B5F", "10\u03BCF", "10 UF")
            .forEach { assertParsed(it, MeasureUnit.FARAD, "0.00001") }
    }

    @Test
    fun `small m and big M are different`() {
        assertParsed("5m", MeasureUnit.OHM, "0.005")
        assertParsed("5M", MeasureUnit.OHM, "5000000")
        assertParsed("5meg", MeasureUnit.OHM, "5000000")
    }

    @Test
    fun `a frequency is never in thousandths, so small m is a million there`() {
        assertParsed("16mhz", MeasureUnit.HERTZ, "16000000")
        assertParsed("16 MHz", MeasureUnit.HERTZ, "16000000")
        assertParsed("2.4GHz", MeasureUnit.HERTZ, "2400000000")
    }

    @Test
    fun `a jumper has zero ohms`() {
        assertParsed("0", MeasureUnit.OHM, "0")
        assertParsed("0R", MeasureUnit.OHM, "0")
    }

    @Test
    fun `a value can start with the dot`() {
        assertParsed(".25W", MeasureUnit.WATT, "0.25")
    }

    @Test
    fun `a comma that may separate thousands is not guessed`() {
        assertNotParsed("4,700", MeasureUnit.OHM)
        assertNotParsed("10,000 k", MeasureUnit.OHM)
        assertParsed("0,047u", MeasureUnit.FARAD, "0.000000047")
        assertParsed("4,75k", MeasureUnit.OHM, "4750")
    }

    @Test
    fun `a value of another unit is not taken`() {
        assertNotParsed("10uF", MeasureUnit.OHM)
        assertNotParsed("5V", MeasureUnit.AMPERE)
    }

    @Test
    fun `a size that the unit never has is not taken`() {
        assertNotParsed("100MF", MeasureUnit.FARAD)
    }

    @Test
    fun `text that is not a value is not taken`() {
        listOf("", " ", "k", "R", "abc", "-5", "4.7.1", "4.7k3", "4k7k", "1e3", "4 7", "٤k", "1/4", "9".repeat(33))
            .forEach { assertNotParsed(it, MeasureUnit.OHM) }
    }

    private fun assertParsed(text: String, unit: MeasureUnit, expected: String) {
        assertWithMessage(text).that(parseMeasure(text, unit)).isEqualTo(Measure(BigDecimal(expected), unit))
    }

    private fun assertNotParsed(text: String, unit: MeasureUnit) {
        assertWithMessage(text).that(parseMeasure(text, unit)).isNull()
    }
}
