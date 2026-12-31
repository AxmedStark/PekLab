package az.pekstudios.peklab.core.units

/** What a value of a part is measured in. */
enum class MeasureUnit(
    val symbol: String,
    /** Other ways to write the symbol. Big and small letters are the same. */
    internal val otherNames: List<String> = emptyList(),
    /** The sizes a person may type. */
    internal val sizes: Set<Size>,
    /** The sizes the app shows. */
    internal val shownSizes: Set<Size> = sizes,
) {
    OHM("Ω", listOf("\u2126", "ohms", "ohm", "R"), setOf(Size.MILLI, Size.ONE, Size.KILO, Size.MEGA, Size.GIGA)),

    /** Shops write 4700 µF, not 4.7 mF. */
    FARAD(
        symbol = "F",
        sizes = setOf(Size.PICO, Size.NANO, Size.MICRO, Size.MILLI, Size.ONE),
        shownSizes = setOf(Size.PICO, Size.NANO, Size.MICRO, Size.ONE),
    ),
    HENRY("H", sizes = setOf(Size.PICO, Size.NANO, Size.MICRO, Size.MILLI, Size.ONE)),
    VOLT("V", sizes = setOf(Size.NANO, Size.MICRO, Size.MILLI, Size.ONE, Size.KILO)),
    AMPERE("A", sizes = setOf(Size.PICO, Size.NANO, Size.MICRO, Size.MILLI, Size.ONE, Size.KILO)),
    WATT("W", sizes = setOf(Size.MICRO, Size.MILLI, Size.ONE, Size.KILO, Size.MEGA)),
    HERTZ("Hz", sizes = setOf(Size.ONE, Size.KILO, Size.MEGA, Size.GIGA)),
}

/** The letter before a unit: k in kΩ. */
internal enum class Size(val symbol: String, val power: Int, val otherNames: Set<String> = emptySet()) {
    PICO("p", -12, setOf("P")),
    NANO("n", -9, setOf("N")),

    /** Two different signs look like µ, and many people type u. */
    MICRO("\u00B5", -6, setOf("\u03BC", "u", "U")),
    MILLI("m", -3),
    ONE("", 0),
    KILO("k", 3, setOf("K")),
    MEGA("M", 6, setOf("meg", "Meg", "MEG")),
    GIGA("G", 9, setOf("g")),
    ;

    fun isWritten(text: String): Boolean = text == symbol || text in otherNames
}
