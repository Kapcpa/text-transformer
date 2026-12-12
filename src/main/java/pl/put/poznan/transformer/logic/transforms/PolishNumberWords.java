package pl.put.poznan.transformer.logic.transforms;

/**
 * Converts integers from 0 to 1000 and decimal numbers up to hundredths
 * to their Polish spelled-out form: {@code 23 -> "dwadzieścia trzy"},
 * {@code 12,5 -> "dwanaście i pięć dziesiątych"}.
 *
 * <p>Utility class, not meant to be instantiated.</p>
 */
public final class PolishNumberWords {

    /** The largest integer value supported by this class. */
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
     * Spells out a number with an optional fractional part (1 or 2 decimal digits) in Polish.
     *
     * @param integerPart      integer part between 0 and {@link #MAX} inclusive
     * @param fractionalDigits 1 or 2 fractional digits (e.g. {@code "5"} or {@code "05"}),
     *                         or {@code null}/empty when there is no fractional part
     * @return the number in words, e.g. {@code (12, "5") -> "dwanaście i pięć dziesiątych"}
     * @throws IllegalArgumentException if {@code integerPart} is out of range or
     *                                  {@code fractionalDigits} is not 1-2 ASCII digits
     */
    public static String decimalToWords(int integerPart, String fractionalDigits) {
        String wholeWords = integerToWords(integerPart);
        if (fractionalDigits == null || fractionalDigits.isEmpty()) {
            return wholeWords;
        }
        if (fractionalDigits.length() > 2 || !isAsciiDigits(fractionalDigits)) {
            throw new IllegalArgumentException("Fractional part must be 1 or 2 digits: " + fractionalDigits);
        }

        int fractionValue = Integer.parseInt(fractionalDigits);
        if (fractionValue == 0) {
            return wholeWords;
        }

        return wholeWords + " i " + fractionToWords(fractionValue, fractionalDigits.length());
    }

    /**
     * Spells out a non-zero fractional numerator together with its Polish denominator
     * (tenths for 1 digit, hundredths for 2 digits).
     *
     * @param value fractional numerator (1-9 for tenths, 1-99 for hundredths)
     * @param scale number of fractional digits (1 or 2)
     * @return fractional part in words, e.g. {@code "pięć dziesiątych"}
     */
    private static String fractionToWords(int value, int scale) {
        String numerator = feminineNumberToWords(value);
        String denominator = denominatorWord(value, scale);
        return numerator + " " + denominator;
    }

    /**
     * Returns the Polish feminine form of a number in 1-99 (used with "dziesiąta"/"setna").
     *
     * @param number number between 1 and 99
     * @return number in words using feminine forms {@code "jedna"} and {@code "dwie"}
     */
    private static String feminineNumberToWords(int number) {
        if (number == 1) {
            return "jedna";
        }
        if (number == 2) {
            return "dwie";
        }
        if (number > 20 && number % 10 == 2) {
            return TENS[number / 10] + " dwie";
        }
        return integerToWords(number);
    }

    /**
     * Selects the inflected Polish denominator ("dziesiąta/dziesiąte/dziesiątych"
     * or "setna/setne/setnych") matching the given numerator.
     *
     * @param value numerator value
     * @param scale 1 for tenths, 2 for hundredths
     * @return inflected denominator word
     */
    private static String denominatorWord(int value, int scale) {
        boolean isTenths = scale == 1;
        if (value == 1) {
            return isTenths ? "dziesiąta" : "setna";
        }
        int lastDigit = value % 10;
        if (lastDigit >= 2 && lastDigit <= 4 && (value < 10 || value > 20)) {
            return isTenths ? "dziesiąte" : "setne";
        }
        return isTenths ? "dziesiątych" : "setnych";
    }

    /**
     * Checks whether all characters in the string are ASCII digits {@code '0'-'9'}.
     *
     * @param text string to check
     * @return {@code true} if every character is an ASCII digit
     */
    private static boolean isAsciiDigits(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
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
