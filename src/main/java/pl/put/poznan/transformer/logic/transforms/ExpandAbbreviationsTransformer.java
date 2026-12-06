package pl.put.poznan.transformer.logic.transforms;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pl.put.poznan.transformer.logic.TextTransformer;
import pl.put.poznan.transformer.logic.TransformerDecorator;

/**
 * Expands predefined abbreviations to their full form:
 * {@code Pan Prof. spóźnił się -> Pan Profesor spóźnił się}.
 *
 * <p>Registered as {@code expand}. Supported abbreviations: {@code prof.}, {@code dr},
 * {@code np.}, {@code itd.}. Matching ignores letter case, and the case of the
 * abbreviation is carried over to the full form: {@code np. -> na przykład},
 * {@code Np. -> Na przykład}, {@code NP. -> NA PRZYKŁAD}. An abbreviation is matched
 * only as a whole word, so {@code drzewo} stays unchanged. When an abbreviation with a
 * dot ends the text, the dot is kept as the end of the sentence.</p>
 */
public class ExpandAbbreviationsTransformer extends TransformerDecorator {

    /** Abbreviations (lower case) mapped to their full forms (lower case). */
    private static final Map<String, String> ABBREVIATIONS = Map.of(
            "prof.", "profesor",
            "dr", "doktor",
            "np.", "na przykład",
            "itd.", "i tym podobne");

    /**
     * Matches any of the abbreviations as a whole word. The word must not be preceded by a
     * letter or digit, and an abbreviation without a dot must not be followed by one.
     */
    private static final Pattern PATTERN = Pattern.compile(
            "(?<![\\p{L}\\p{N}])(prof\\.|np\\.|itd\\.|dr(?![\\p{L}\\p{N}]))",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    /**
     * Creates the transformation on top of another transformer.
     *
     * @param wrapped transformer executed before this one
     */
    public ExpandAbbreviationsTransformer(TextTransformer wrapped) {
        super(wrapped);
    }

    /**
     * Replaces every supported abbreviation in the text with its full form.
     *
     * @param text input text
     * @return text with abbreviations expanded
     */
    @Override
    protected String apply(String text) {
        Matcher matcher = PATTERN.matcher(text);
        StringBuilder result = new StringBuilder(text.length());
        while (matcher.find()) {
            String abbreviation = matcher.group(1);
            String expanded = matchCase(ABBREVIATIONS.get(abbreviation.toLowerCase(Locale.ROOT)), abbreviation);
            if (abbreviation.endsWith(".") && matcher.end() == text.length()) {
                expanded += ".";
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(expanded));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * Applies the letter case of the abbreviation to the full form.
     *
     * @param fullForm     full form in lower case
     * @param abbreviation abbreviation as written in the text
     * @return full form in upper case if all letters of the abbreviation are upper case
     *         (and there is more than one), capitalized if only the first letter is upper
     *         case, otherwise unchanged
     */
    private static String matchCase(String fullForm, String abbreviation) {
        String letters = abbreviation.replace(".", "");
        if (letters.length() > 1 && letters.equals(letters.toUpperCase(Locale.ROOT))) {
            return fullForm.toUpperCase(Locale.ROOT);
        }
        if (Character.isUpperCase(letters.charAt(0))) {
            return Character.toUpperCase(fullForm.charAt(0)) + fullForm.substring(1);
        }
        return fullForm;
    }
}
