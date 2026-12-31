package az.pekstudios.peklab.core.units

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import java.math.BigDecimal

class MeasureTest {

    @Test
    fun `zeros at the end do not make another value`() {
        val short = Measure(BigDecimal("4700"), MeasureUnit.OHM)
        val long = Measure(BigDecimal("4700.00"), MeasureUnit.OHM)

        assertThat(short).isEqualTo(long)
        assertThat(short.hashCode()).isEqualTo(long.hashCode())
    }

    @Test
    fun `the same number of another unit is another value`() {
        assertThat(Measure(BigDecimal.TEN, MeasureUnit.VOLT)).isNotEqualTo(Measure(BigDecimal.TEN, MeasureUnit.AMPERE))
    }

    @Test
    fun `a value is shown in the size that fits`() {
        assertShown("4700", MeasureUnit.OHM, "4.7 kΩ")
        assertShown("999", MeasureUnit.OHM, "999 Ω")
        assertShown("1000", MeasureUnit.OHM, "1 kΩ")
        assertShown("0.22", MeasureUnit.OHM, "220 mΩ")
        assertShown("0", MeasureUnit.OHM, "0 Ω")
        assertShown("0.0000001", MeasureUnit.FARAD, "100 nF")
        assertShown("16000000", MeasureUnit.HERTZ, "16 MHz")
    }

    @Test
    fun `a value below the smallest size keeps all its digits`() {
        assertShown("0.0000000000005", MeasureUnit.FARAD, "0.5 pF")
    }

    @Test
    fun `big capacitors stay in microfarads, as shops write them`() {
        assertShown("0.0047", MeasureUnit.FARAD, "4700 µF")
        assertShown("1.5", MeasureUnit.FARAD, "1.5 F")
    }

    @Test
    fun `what is shown can be typed in again`() {
        val numbers = listOf("0", "0.000000000001", "0.00033", "0.5", "1", "47", "999.9", "1234567", "2400000000")
        for (unit in MeasureUnit.entries) {
            for (number in numbers) {
                val measure = Measure(BigDecimal(number), unit)
                assertWithMessage(measure.toString()).that(parseMeasure(measure.toString(), unit)).isEqualTo(measure)
            }
        }
    }

    private fun assertShown(number: String, unit: MeasureUnit, expected: String) {
        assertThat(Measure(BigDecimal(number), unit).toString()).isEqualTo(expected)
    }
}
