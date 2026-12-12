package pl.put.poznan.transformer.logic.transforms;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pl.put.poznan.transformer.logic.TextTransformer;
import pl.put.poznan.transformer.logic.TransformerDecorator;

/**
 * Replaces predefined full phrases with their abbreviated forms:
 * {@code Pieczywo to na przykład chleb i bułki -> Pieczywo to np. chleb i bułki}.
 *
 * <p>Registered as {@code abbreviate}. Supported phrases: {@code na przykład} ({@code np.}),
 * {@code między innymi} ({@code m.in.}), and {@code i tym podobne} ({@code itd.}). Matching
 * ignores letter case, and the case of the phrase is carried over to the abbreviation:
 * {@code na przykład -> np.}, {@code Na przykład -> Np.}, {@code NA PRZYKŁAD -> NP.}.
 * Phrases are matched only as whole words, so partial matches remain unchanged.</p>
 */
public class AbbreviateTransformer extends TransformerDecorator {

    /** Full phrases (lower case) mapped to their abbreviations (lower case). */
    private static final Map<String, String> PHRASES = Map.of(
        "na przykład", "np.",
        "między innymi", "m.in.",
        "i tym podobne", "itd.");

    /**
     * Matches any of the supported phrases as whole words. The phrase must not be
     * preceded or followed by a letter or digit.
     */
    private static final Pattern PATTERN = Pattern.compile(
        "(?<![\\p{L}\\p{N}])(na przykład|między innymi|i tym podobne)(?![\\p{L}\\p{N}])",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    /**
     * Creates the transformation on top of another transformer.
     *
     * @param wrapped transformer executed before this one
     */
    public AbbreviateTransformer(TextTransformer wrapped) {
        super(wrapped);
    }

    /**
     * Replaces every supported phrase in the text with its abbreviation.
     *
     * @param text input text
     * @return text with phrases abbreviated
     */
    @Override
    protected String apply(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        Matcher matcher = PATTERN.matcher(text);
        StringBuilder result = new StringBuilder(text.length());
        while (matcher.find()) {
            String phrase = matcher.group(1);
            String abbreviation = matchCase(
                PHRASES.get(phrase.toLowerCase(Locale.ROOT)), phrase);
            if (abbreviation.endsWith(".")
                && matcher.end() < text.length()
                && text.charAt(matcher.end()) == '.') {
                abbreviation = abbreviation.substring(0, abbreviation.length() - 1);
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(abbreviation));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * Applies the letter case of the original phrase to the abbreviation.
     *
     * @param abbreviation abbreviation in lower case
     * @param original     original phrase as written in the text
     * @return abbreviation in upper case if all letters of the original phrase are upper
     *         case (and there is more than one), capitalized if only the first letter is
     *         upper case, otherwise unchanged
     */
    private static String matchCase(String abbreviation, String original) {
        String letters = original.replaceAll("[^\\p{L}]", "");
        if (letters.length() > 1 && letters.equals(letters.toUpperCase(Locale.ROOT))) {
            return abbreviation.toUpperCase(Locale.ROOT);
        }
        if (!letters.isEmpty() && Character.isUpperCase(letters.charAt(0))) {
            return Character.toUpperCase(abbreviation.charAt(0)) + abbreviation.substring(1);
        }
        return abbreviation;
    }
}
