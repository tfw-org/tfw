package tfw.immutable.ila.bitila;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import tfw.immutable.Bit;

public final class BitIlaCheck {
    private BitIlaCheck() {}

    public static void checkGetArguments(final BitIla ila) throws IOException {
        final long ilaLength = ila.lengthInBits();
        final long[] array = new long[1];

        assertThatThrownBy(() -> ila.get(null, 0, 0, 1)).isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> ila.get(array, -1, 0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("offset (=-1) < 0 not allowed!");

        assertThatThrownBy(() -> ila.get(array, 0, -1, 1)).isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> ila.get(array, 0, 0, -1)).isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> ila.get(array, Bit.MAX_BITS_IN_ARRAY + 1, 0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("arrayOffsetInBits (=" + (Bit.MAX_BITS_IN_ARRAY + 1) + ") > MAX_BITS_IN_ARRAY (="
                        + Bit.MAX_BITS_IN_ARRAY + ") not allowed!");

        assertThatThrownBy(() -> ila.get(array, 0, 0, Bit.MAX_BITS_IN_ARRAY + 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=" + (Bit.MAX_BITS_IN_ARRAY + 1) + ") > MAX_BITS_IN_ARRAY (="
                        + Bit.MAX_BITS_IN_ARRAY + ") not allowed!");

        assertThatThrownBy(() -> ila.get(array, 65, 0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("offset (=65) > arrayLengthInBits (=64) not allowed!");

        assertThatThrownBy(() -> ila.get(array, 63, 0, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("length (=2) > 1 not allowed!");

        assertThatThrownBy(() -> ila.get(array, 0, ilaLength + 1, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("start (=" + (ilaLength + 1) + ") > Ila.lengthInBits() (=" + ilaLength + ") not allowed!");

        assertThatThrownBy(() -> ila.get(array, 0, ilaLength - 1, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("length (=2) > Ila.lengthInBits()-start (=1) not allowed!");
    }
}
