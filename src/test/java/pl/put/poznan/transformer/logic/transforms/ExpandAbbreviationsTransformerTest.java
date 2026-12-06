package pl.put.poznan.transformer.logic.transforms;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import pl.put.poznan.transformer.logic.PlainText;
import pl.put.poznan.transformer.logic.TransformerFactory;

class ExpandAbbreviationsTransformerTest {

    private final ExpandAbbreviationsTransformer transformer =
            new ExpandAbbreviationsTransformer(new PlainText());

    @Test
    void expandsProfessorKeepingCapitalLetter() {
        assertThat(transformer.transform("Pan Prof. spóźnił się na zajęcia"))
                .isEqualTo("Pan Profesor spóźnił się na zajęcia");
    }

    @Test
    void expandsDoctor() {
        assertThat(transformer.transform("wizyta u dr Nowaka")).isEqualTo("wizyta u doktor Nowaka");
    }

    @Test
    void expandsForExample() {
        assertThat(transformer.transform("owoce, np. jabłka")).isEqualTo("owoce, na przykład jabłka");
    }

    @Test
    void expandsAndSoOn() {
        assertThat(transformer.transform("chleb, bułki itd., a potem"))
                .isEqualTo("chleb, bułki i tym podobne, a potem");
    }

    @Test
    void keepsCapitalLetterOfAbbreviation() {
        assertThat(transformer.transform("Np. jabłka")).isEqualTo("Na przykład jabłka");
    }

    @Test
    void writesFullFormInUpperCaseWhenAbbreviationIsUpperCase() {
        assertThat(transformer.transform("NP. JABŁKA")).isEqualTo("NA PRZYKŁAD JABŁKA");
    }

    @Test
    void keepsDotWhenAbbreviationEndsSentence() {
        assertThat(transformer.transform("Kupiłem chleb, bułki itd."))
                .isEqualTo("Kupiłem chleb, bułki i tym podobne.");
    }

    @Test
    void doesNotChangeAbbreviationInsideWord() {
        assertThat(transformer.transform("drzewo i kodr")).isEqualTo("drzewo i kodr");
    }

    @Test
    void expandsEveryOccurrence() {
        assertThat(transformer.transform("dr i prof. oraz dr"))
                .isEqualTo("doktor i profesor oraz doktor");
    }

    @Test
    void isRegisteredInFactoryAsExpand() {
        assertThat(new TransformerFactory().create(List.of("expand", "upper")).transform("np. to"))
                .isEqualTo("NA PRZYKŁAD TO");
    }
}
