package pl.put.poznan.transformer.logic.transforms;

/**
 * Converts integers from 0 to 1000 to their Polish spelled-out form:
 * {@code 23 -> "dwadzieścia trzy"}.
 *
 * <p>Utility class, not meant to be instantiated.</p>
 */
public final class PolishNumberWords {

    /** The largest number supported by this class. */
    public static final int MAX = 1000;

    /** Words for 0-9 (index = digit). */
    private static final String[] UNITS = {
        "zero", "jeden", "dwa", "trzy", "cztery", "pięć", "sześć", "siedem", "osiem", "dziewięć"
    };

    /** Words for 10-19 (index = number - 10). */
    private static final String[] TEENS = {
        "dziesięć", "jedenaście", "dwanaście", "trzynaście", "czternaście",
        "piętnaście", "szesnaście", "siedemnaście", "osiemnaście", "dziewiętnaście"
    };

    /** Words for 20, 30, ..., 90 (index = tens digit, indexes 0 and 1 are unused). */
    private static final String[] TENS = {
        "", "", "dwadzieścia", "trzydzieści", "czterdzieści", "pięćdziesiąt",
        "sześćdziesiąt", "siedemdziesiąt", "osiemdziesiąt", "dziewięćdziesiąt"
    };

    /** Words for 100, 200, ..., 900 (index = hundreds digit, index 0 is unused). */
    private static final String[] HUNDREDS = {
        "", "sto", "dwieście", "trzysta", "czterysta", "pięćset",
        "sześćset", "siedemset", "osiemset", "dziewięćset"
    };

    /** Word for 1000. */
    private static final String THOUSAND = "tysiąc";

    private PolishNumberWords() {
        // utility class
    }

    /**
     * Spells out an integer in Polish.
     *
     * @param number integer between 0 and {@link #MAX} inclusive
     * @return the number in words, e.g. {@code 115 -> "sto piętnaście"}
     * @throws IllegalArgumentException if the number is outside 0-{@value #MAX}
     */
    public static String integerToWords(int number) {
        if (number < 0 || number > MAX) {
            throw new IllegalArgumentException("Number out of range 0-" + MAX + ": " + number);
        }
        if (number == 0) {
            return UNITS[0];
        }
        if (number == MAX) {
            return THOUSAND;
        }

        StringBuilder words = new StringBuilder();
        int hundreds = number / 100;
        int rest = number % 100;

        if (hundreds > 0) {
            append(words, HUNDREDS[hundreds]);
        }
        if (rest >= 10 && rest < 20) {
            append(words, TEENS[rest - 10]);
        } else {
            if (rest >= 20) {
                append(words, TENS[rest / 10]);
            }
            if (rest % 10 > 0) {
                append(words, UNITS[rest % 10]);
            }
        }
        return words.toString();
    }

    /**
     * Appends a word to the builder, separating it from the previous one with a space.
     *
     * @param builder target builder
     * @param word    word to append
     */
    private static void append(StringBuilder builder, String word) {
        if (builder.length() > 0) {
            builder.append(' ');
        }
        builder.append(word);
    }
}