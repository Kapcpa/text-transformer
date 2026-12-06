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
}