package pl.put.poznan.transformer.logic.transforms;

import pl.put.poznan.transformer.logic.TextTransformer;
import pl.put.poznan.transformer.logic.TransformerDecorator;

/**
 * Reverses the text while keeping the letter case on each position: {@code MirEk -> KerIm}.
 *
 * <p>Registered as {@code inverse}. The characters are written in reverse order, but
 * whether a position holds an upper or lower case letter is taken from the original
 * text. Positions that held a character without case (digit, space, punctuation) keep
 * the reversed character unchanged. Works on Unicode code points, so all UTF-8
 * characters, including those outside the Basic Multilingual Plane, are reversed
 * correctly.</p>
 */
public class InverseTransformer extends TransformerDecorator {

    /**
     * Creates the transformation on top of another transformer.
     *
     * @param wrapped transformer executed before this one
     */
    public InverseTransformer(TextTransformer wrapped) {
        super(wrapped);
    }

    /**
     * Reverses the text and applies the case pattern of the original text.
     *
     * @param text input text
     * @return reversed text with letter case kept on each position
     */
    @Override
    protected String apply(String text) {
        int[] original = text.codePoints().toArray();
        StringBuilder result = new StringBuilder(text.length());
        for (int i = 0; i < original.length; i++) {
            int reversed = original[original.length - 1 - i];
            result.appendCodePoint(matchCase(reversed, original[i]));
        }
        return result.toString();
    }

    /**
     * Converts a character to the case of the pattern character.
     *
     * @param codePoint character to convert
     * @param pattern   character whose case is copied
     * @return {@code codePoint} in upper case if the pattern is upper case, in lower case
     *         if the pattern is lower case, otherwise unchanged
     */
    private static int matchCase(int codePoint, int pattern) {
        if (Character.isUpperCase(pattern) || Character.isTitleCase(pattern)) {
            return Character.toUpperCase(codePoint);
        }
        if (Character.isLowerCase(pattern)) {
            return Character.toLowerCase(codePoint);
        }
        return codePoint;
    }
}
