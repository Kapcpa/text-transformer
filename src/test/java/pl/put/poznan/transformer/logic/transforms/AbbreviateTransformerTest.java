package pl.put.poznan.transformer.logic.transforms;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import pl.put.poznan.transformer.logic.PlainText;
import pl.put.poznan.transformer.logic.TransformerFactory;

/**
 * Unit tests for {@link AbbreviateTransformer}.
 */
class AbbreviateTransformerTest {

    private final AbbreviateTransformer transformer =
        new AbbreviateTransformer(new PlainText());

    @Test
    void abbreviatesNaPrzyklad() {
        assertThat(transformer.transform("Pieczywo to na przykład chleb i bułki"))
            .isEqualTo("Pieczywo to np. chleb i bułki");
    }

    @Test
    void abbreviatesMiedzyInnymi() {
        assertThat(transformer.transform("Kupiliśmy między innymi jabłka i gruszki"))
            .isEqualTo("Kupiliśmy m.in. jabłka i gruszki");
    }

    @Test
    void abbreviatesITymPodobne() {
        assertThat(transformer.transform("Zeszyty, długopisy i tym podobne przybory"))
            .isEqualTo("Zeszyty, długopisy itd. przybory");
    }

    @Test
    void abbreviatesMultiplePhrasesInOneSentence() {
        assertThat(transformer.transform(
            "W sklepie są na przykład owoce, między innymi banany i tym podobne."))
            .isEqualTo("W sklepie są np. owoce, m.in. banany itd.");
    }

    @Test
    void preservesLetterCase() {
        assertThat(transformer.transform("na przykład")).isEqualTo("np.");
        assertThat(transformer.transform("Na przykład")).isEqualTo("Np.");
        assertThat(transformer.transform("NA PRZYKŁAD")).isEqualTo("NP.");

        assertThat(transformer.transform("między innymi")).isEqualTo("m.in.");
        assertThat(transformer.transform("Między innymi")).isEqualTo("M.in.");
        assertThat(transformer.transform("MIĘDZY INNYMI")).isEqualTo("M.IN.");

        assertThat(transformer.transform("i tym podobne")).isEqualTo("itd.");
        assertThat(transformer.transform("I tym podobne")).isEqualTo("Itd.");
        assertThat(transformer.transform("I TYM PODOBNE")).isEqualTo("ITD.");
    }

    @Test
    void doesNotAbbreviatePartialWords() {
        assertThat(transformer.transform(
            "Ona przykładowo lubi pomiędzy innymi rzeczami i tym podobnego typu."))
            .isEqualTo(
                "Ona przykładowo lubi pomiędzy innymi rzeczami i tym podobnego typu.");
    }

    @Test
    void avoidsDuplicatePeriodAtEndOfSentence() {
        assertThat(transformer.transform("To jest na przykład.")).isEqualTo("To jest np.");
        assertThat(transformer.transform("To jest między innymi.")).isEqualTo("To jest m.in.");
    }

    @Test
    void handlesEmptyAndUnchangedText() {
        assertThat(transformer.transform("")).isEmpty();
        assertThat(transformer.transform("Zwykły tekst bez skrótów."))
            .isEqualTo("Zwykły tekst bez skrótów.");
    }

    @Test
    void isRegisteredInFactoryAsAbbreviate() {
        assertThat(new TransformerFactory().create(List.of("abbreviate", "upper"))
            .transform("To jest na przykład test"))
            .isEqualTo("TO JEST NP. TEST");
    }
}
