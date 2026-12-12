package pl.put.poznan.transformer.logic.transforms;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pl.put.poznan.transformer.logic.TextTransformer;
import pl.put.poznan.transformer.logic.TransformerDecorator;

/**
 * Replaces numbers in text with their Polish word representation:
 * {@code Wpłać 100 złotych -> Wpłać sto złotych}.
 *
 * <p>Registered as {@code numbers}. Supports standalone integers from {@code 0} to
 * {@value PolishNumberWords#MAX} and decimal numbers with 1 or 2 fractional digits
 * separated by a comma or dot (e.g. {@code 12,5 -> dwanaście i pięć dziesiątych}).
 * Numbers outside the supported range, attached to letters (e.g. {@code v2}),
 * or having more than two decimal places are left unchanged. A minus sign directly before
 * a number makes it negative (left unchanged), unless it stands between two digits, where
 * it is treated as a range: {@code 8-16 -> osiem-szesnaście}.</p>
 */
public class NumberToWordsTransformer extends TransformerDecorator {

    /**
     * Matches standalone non-negative numbers (not preceded by a letter, digit, comma,
     * dot, or a minus sign that does not follow a digit, and not followed by a letter, digit,
     * or another decimal separator with digits) with an optional 1- or 2-digit fractional part.
     */
    private static final Pattern NUMBER_PATTERN = Pattern.compile(
            "(?<![\\p{L}\\p{N}.,])(?<![^\\p{N}]-)(?<!^-)(\\d+)(?:[.,](\\d{1,2}))?(?![\\p{L}\\p{N}]|[.,]\\d)");

    /**
     * Creates the transformation on top of another transformer.
     *
     * @param wrapped transformer executed before this one
     */
    public NumberToWordsTransformer(TextTransformer wrapped) {
        super(wrapped);
    }

    /**
     * Replaces every supported number in the text with Polish words.
     *
     * @param text input text
     * @return text with supported numbers spelled out in Polish
     */
    @Override
    protected String apply(String text) {
        Matcher matcher = NUMBER_PATTERN.matcher(text);
        StringBuilder result = new StringBuilder(text.length());
        while (matcher.find()) {
            String replacement = convertMatch(matcher.group(0), matcher.group(1), matcher.group(2));
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * Converts a single regex match to words if the integer part is within 0-{@value PolishNumberWords#MAX}.
     *
     * @param rawMatch         original matched substring
     * @param integerDigits    matched integer part digits
     * @param fractionalDigits matched fractional digits (1 or 2), or {@code null}
     * @return Polish words for supported numbers, or {@code rawMatch} if out of range
     */
    private static String convertMatch(String rawMatch, String integerDigits, String fractionalDigits) {
        if (integerDigits.length() > 4) {
            return rawMatch;
        }
        int integerPart = Integer.parseInt(integerDigits);
        if (integerPart > PolishNumberWords.MAX) {
            return rawMatch;
        }
        return PolishNumberWords.decimalToWords(integerPart, fractionalDigits);
    }
}
