package pl.put.poznan.transformer.logic.transforms;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import pl.put.poznan.transformer.logic.PlainText;
import pl.put.poznan.transformer.logic.TransformerFactory;

class InverseTransformerTest {

    private final InverseTransformer transformer = new InverseTransformer(new PlainText());

    @Test
    void reversesTextKeepingCaseOnPositions() {
        assertThat(transformer.transform("MirEk")).isEqualTo("KerIm");
    }

    @Test
    void reversesLowerCaseText() {
        assertThat(transformer.transform("ala ma kota")).isEqualTo("atok am ala");
    }

    @Test
    void keepsCaseOfFirstLetterInSentence() {
        assertThat(transformer.transform("Ala ma kota")).isEqualTo("Atok am ala");
    }

    @Test
    void leavesCharactersWithoutCaseUnchanged() {
        assertThat(transformer.transform("Ab1 2!")).isEqualTo("!2 1bA");
    }

    @Test
    void supportsPolishLetters() {
        assertThat(transformer.transform("Żółw")).isEqualTo("Włóż");
    }

    @Test
    void supportsCharactersOutsideBasicPlane() {
        assertThat(transformer.transform("a😀B")).isEqualTo("b😀A");
    }

    @Test
    void returnsEmptyTextUnchanged() {
        assertThat(transformer.transform("")).isEmpty();
    }

    @Test
    void isAppliedTwiceGivesOriginalText() {
        InverseTransformer twice = new InverseTransformer(transformer);
        assertThat(twice.transform("MirEk")).isEqualTo("MirEk");
    }

    @Test
    void isRegisteredInFactoryAsInverse() {
        assertThat(new TransformerFactory().create(List.of("inverse", "upper")).transform("Mirek"))
                .isEqualTo("KERIM");
    }
}
