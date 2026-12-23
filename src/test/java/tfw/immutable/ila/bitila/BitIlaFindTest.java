package tfw.immutable.ila.bitila;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import tfw.immutable.Bit;
import tfw.immutable.ila.longila.LongIla;
import tfw.immutable.ila.longila.LongIlaFromArray;

final class BitIlaFindTest {
    @Test
    void bitIlaFindInvalidParametersTest() {
        final LongIla longIla = LongIlaFromArray.create(new long[1]);
        final BitIla bitIla = BitIlaFromLongIla.create(longIla, 0, 63);

        assertThatThrownBy(() -> BitIlaFind.find((BitIla) null, 0, 0, new boolean[1], new long[1]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFind.find(bitIla, -1, 0, new boolean[1], new long[1]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFind.find(bitIla, 0, -1, new boolean[1], new long[1]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFind.find(bitIla, 0, 0, null, new long[1]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFind.find(bitIla, 0, 0, new boolean[0], new long[1]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFind.find(bitIla, 0, 0, new boolean[1], null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFind.find(bitIla, 0, 0, new boolean[1], new long[0]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFind.find(bitIla, 0, Bit.MAX_BITS_IN_ARRAY + 1, new boolean[1], new long[1]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFind.find(bitIla, Bit.MAX_BITS_IN_ARRAY + 1, 0, new boolean[1], new long[1]))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void bitArrayFindInvalidParametersTest() {
        assertThatThrownBy(() -> BitIlaFind.find((long[]) null, 0, 0, new boolean[1], new long[1]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFind.find(new long[0], -1, 0, new boolean[1], new long[1]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFind.find(new long[0], 0, -1, new boolean[1], new long[1]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFind.find(new long[0], 0, 0, null, new long[1]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFind.find(new long[0], 0, 0, new boolean[0], new long[1]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFind.find(new long[0], 0, 0, new boolean[1], null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFind.find(new long[0], 0, 0, new boolean[1], new long[0]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(
                        () -> BitIlaFind.find(new long[0], Bit.MAX_BITS_IN_ARRAY + 1, 0, new boolean[1], new long[1]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(
                        () -> BitIlaFind.find(new long[0], 0, Bit.MAX_BITS_IN_ARRAY + 1, new boolean[1], new long[1]))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void findAcrossLongBoundaryTest() {
        final long[] array = new long[2];
        BitIlaUtil.setBit(array, 70, 1);

        assertThat(BitIlaFind.find(array, 0, 128, new boolean[] {true}, new long[] {0}))
                .isEqualTo(70);
    }

    @Test
    void bitArrayFindRangeValidationTest() {
        final long[] array = new long[1];
        final boolean[] pattern = {true};
        final long[] patternLocations = {0};

        assertThatThrownBy(() -> BitIlaFind.find(array, Bit.MAX_BITS_IN_ARRAY + 1, 0, pattern, patternLocations))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("offset (=" + (Bit.MAX_BITS_IN_ARRAY + 1) + ") > MAX_BITS_IN_ARRAY (="
                        + Bit.MAX_BITS_IN_ARRAY + ") not allowed!");

        assertThatThrownBy(() -> BitIlaFind.find(array, 0, Bit.MAX_BITS_IN_ARRAY + 1, pattern, patternLocations))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("length (=" + (Bit.MAX_BITS_IN_ARRAY + 1) + ") > MAX_BITS_IN_ARRAY (="
                        + Bit.MAX_BITS_IN_ARRAY + ") not allowed!");

        assertThatThrownBy(() -> BitIlaFind.find(array, 65, 0, pattern, patternLocations))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("offset (=65) > arrayLengthInBits (=64) not allowed!");

        assertThatThrownBy(() -> BitIlaFind.find(array, 63, 2, pattern, patternLocations))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("length (=2) > 1 not allowed!");
    }
}
