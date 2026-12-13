package pl.put.poznan.transformer.logic.transforms;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import pl.put.poznan.transformer.logic.PlainText;
import pl.put.poznan.transformer.logic.TransformerFactory;

class NumberToWordsTransformerTest {

    private final NumberToWordsTransformer transformer = new NumberToWordsTransformer(new PlainText());

    @Test
    void convertsIntegersInSentence() {
        assertThat(transformer.transform("Wpłać 100 złotych na konto"))
                .isEqualTo("Wpłać sto złotych na konto");
        assertThat(transformer.transform("Od 0 do 1000 punktów"))
                .isEqualTo("Od zero do tysiąc punktów");
    }

    @Test
    void convertsCompoundAndTeenNumbers() {
        assertThat(transformer.transform("Mam 15 kotów i 42 psy"))
                .isEqualTo("Mam piętnaście kotów i czterdzieści dwa psy");
        assertThat(transformer.transform("Rok 999 był dawno"))
                .isEqualTo("Rok dziewięćset dziewięćdziesiąt dziewięć był dawno");
    }

    @Test
    void convertsDecimalsWithCommaAndDot() {
        assertThat(transformer.transform("Cena to 12,5 zł lub 3.05 euro"))
                .isEqualTo("Cena to dwanaście i pięć dziesiątych zł lub trzy i pięć setnych euro");
        assertThat(transformer.transform("Wynik 0,01 oraz 2,00"))
                .isEqualTo("Wynik zero i jedna setna oraz dwa");
    }

    @Test
    void keepsPunctuationAfterNumber() {
        assertThat(transformer.transform("Masz 7, a ja mam 10."))
                .isEqualTo("Masz siedem, a ja mam dziesięć.");
    }

    @Test
    void leavesUnsupportedNumbersUnchanged() {
        assertThat(transformer.transform("Liczba 1001 oraz 2026 zostają"))
                .isEqualTo("Liczba 1001 oraz 2026 zostają");
        assertThat(transformer.transform("Ułamek 1,234 i ujemna -5"))
                .isEqualTo("Ułamek 1,234 i ujemna -5");
        assertThat(transformer.transform("Wersja v2 i kod 123abc"))
                .isEqualTo("Wersja v2 i kod 123abc");
    }

    @Test
    void returnsEmptyTextUnchanged() {
        assertThat(transformer.transform("")).isEmpty();
    }

    @Test
    void isRegisteredInFactoryAsNumbersAndChainsWithOtherTransforms() {
        assertThat(new TransformerFactory().create(List.of("numbers", "upper")).transform("mam 21 lat"))
                .isEqualTo("MAM DWADZIEŚCIA JEDEN LAT");
    }
    @Test
    void convertsHyphenatedNumberRanges() {
        assertThat(transformer.transform("Godziny pracy 8-16 oraz 1,5-2,5 godziny"))
                .isEqualTo("Godziny pracy osiem-szesnaście oraz jeden i pięć dziesiątych-dwa i pięć dziesiątych godziny");
    }
}
