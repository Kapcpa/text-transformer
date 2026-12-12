package pl.put.poznan.transformer.logic.transforms;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class PolishNumberWordsTest {

    @Test
    void spellsBoundaryValues() {
        assertThat(PolishNumberWords.integerToWords(0)).isEqualTo("zero");
        assertThat(PolishNumberWords.integerToWords(100)).isEqualTo("sto");
        assertThat(PolishNumberWords.integerToWords(1000)).isEqualTo("tysiąc");
    }

    @Test
    void spellsTeens() {
        assertThat(PolishNumberWords.integerToWords(11)).isEqualTo("jedenaście");
        assertThat(PolishNumberWords.integerToWords(19)).isEqualTo("dziewiętnaście");
    }

    @Test
    void spellsCompoundNumbers() {
        assertThat(PolishNumberWords.integerToWords(23)).isEqualTo("dwadzieścia trzy");
        assertThat(PolishNumberWords.integerToWords(115)).isEqualTo("sto piętnaście");
        assertThat(PolishNumberWords.integerToWords(999)).isEqualTo("dziewięćset dziewięćdziesiąt dziewięć");
    }

    @Test
    void rejectsNumbersOutOfRange() {
        assertThatThrownBy(() -> PolishNumberWords.integerToWords(-1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PolishNumberWords.integerToWords(1001))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void spellsTenthsWithProperPolishInflection() {
        assertThat(PolishNumberWords.decimalToWords(12, "1")).isEqualTo("dwanaście i jedna dziesiąta");
        assertThat(PolishNumberWords.decimalToWords(12, "2")).isEqualTo("dwanaście i dwie dziesiąte");
        assertThat(PolishNumberWords.decimalToWords(12, "5")).isEqualTo("dwanaście i pięć dziesiątych");
    }

    @Test
    void spellsHundredthsWithProperPolishInflection() {
        assertThat(PolishNumberWords.decimalToWords(12, "01")).isEqualTo("dwanaście i jedna setna");
        assertThat(PolishNumberWords.decimalToWords(12, "02")).isEqualTo("dwanaście i dwie setne");
        assertThat(PolishNumberWords.decimalToWords(12, "05")).isEqualTo("dwanaście i pięć setnych");
        assertThat(PolishNumberWords.decimalToWords(0, "75")).isEqualTo("zero i siedemdziesiąt pięć setnych");
        assertThat(PolishNumberWords.decimalToWords(1000, "21")).isEqualTo("tysiąc i dwadzieścia jeden setnych");
    }

    @Test
    void omitsZeroFractionalPart() {
        assertThat(PolishNumberWords.decimalToWords(12, "0")).isEqualTo("dwanaście");
        assertThat(PolishNumberWords.decimalToWords(12, "00")).isEqualTo("dwanaście");
    }

    @Test
    void rejectsInvalidFractionalPart() {
        assertThatThrownBy(() -> PolishNumberWords.decimalToWords(12, "123"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PolishNumberWords.decimalToWords(12, "ab"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
