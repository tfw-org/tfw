package tfw.immutable.ila.bitila;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import org.junit.jupiter.api.Test;
import tfw.immutable.Bit;
import tfw.immutable.ila.longila.LongIlaFromArray;

final class BitIlaReverseTest {
    @Test
    void reverseArgumentsTest() {
        assertThatThrownBy(() -> BitIlaReverse.reverse(null, 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaReverse.reverse(new long[1], -1, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaReverse.reverse(new long[1], 0, -1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaReverse.reverse(new long[1], Bit.MAX_BITS_IN_ARRAY + 1, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaReverse.reverse(new long[1], 0, Bit.MAX_BITS_IN_ARRAY + 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void createArgumentsTest() {
        assertThatThrownBy(() -> BitIlaReverse.create(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void lengthTest() throws IOException {
        final long length = 64;
        final BitIla bitIla1 = BitIlaFromLongIla.create(LongIlaFromArray.create(new long[1]), 0, length);
        final BitIla bitIla = BitIlaReverse.create(bitIla1);

        assertThat(bitIla.lengthInBits()).isEqualTo(length);
    }

    @Test
    void getArgumentsTest() throws IOException {
        final BitIla bitIla1 = BitIlaFromLongIla.create(LongIlaFromArray.create(new long[1]), 0, 64);

        BitIlaCheck.checkGetArguments(BitIlaReverse.create(bitIla1));
    }

    @Test
    void reverseContentTest() {
        final long[] actual = {0x0123456789ABCDEFL, 0xFEDCBA9876543210L, 0x55AA55AA55AA55AAL};
        final long[] expected = actual.clone();
        final int offset = 5;
        final int length = 127;

        for (int i = 0; i < length; i++) {
            final int sourceBit = offset + length - 1 - i;
            final long bit = (actual[sourceBit / Long.SIZE] >>> (Long.SIZE - 1 - sourceBit % Long.SIZE)) & 1L;

            final int destinationBit = offset + i;
            final int destinationLong = destinationBit / Long.SIZE;
            final long mask = 1L << (Long.SIZE - 1 - destinationBit % Long.SIZE);

            expected[destinationLong] = (expected[destinationLong] & ~mask) | (bit == 0 ? 0 : mask);
        }

        BitIlaReverse.reverse(actual, offset, length);

        assertThat(actual).containsExactly(expected);
    }
}
