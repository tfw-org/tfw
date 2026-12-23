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
        assertThatThrownBy(() -> BitIlaReverse.reverse(null, 0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array == null not allowed!");

        assertThatThrownBy(() -> BitIlaReverse.reverse(new long[1], -1, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("offset (=-1) < 0 not allowed!");

        assertThatThrownBy(() -> BitIlaReverse.reverse(new long[1], 0, -1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("length (=-1) < 0 not allowed!");

        assertThatThrownBy(() -> BitIlaReverse.reverse(new long[1], Bit.MAX_BITS_IN_ARRAY + 1, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("offset (=" + (Bit.MAX_BITS_IN_ARRAY + 1) + ") > MAX_BITS_IN_ARRAY (="
                        + Bit.MAX_BITS_IN_ARRAY + ") not allowed!");

        assertThatThrownBy(() -> BitIlaReverse.reverse(new long[1], 0, Bit.MAX_BITS_IN_ARRAY + 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("length (=" + (Bit.MAX_BITS_IN_ARRAY + 1) + ") > MAX_BITS_IN_ARRAY (="
                        + Bit.MAX_BITS_IN_ARRAY + ") not allowed!");

        assertThatThrownBy(() -> BitIlaReverse.reverse(new long[1], 65, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("offset (=65) > arrayLengthInBits (=64) not allowed!");

        assertThatThrownBy(() -> BitIlaReverse.reverse(new long[1], 63, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("length (=2) > 1 not allowed!");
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
        final long[] source = {
            0x0123456789ABCDEFL,
            0xFEDCBA9876543210L,
            0x55AA55AA55AA55AAL,
            0x0F0F0F0F0F0F0F0FL,
            0xA5A5A5A5A5A5A5A5L,
            0xC3C3C3C3C3C3C3C3L
        };

        final int[][] ranges = {
            {0, 0},
            {0, 1},
            {0, 63},
            {0, 64},
            {0, 128},
            {0, 192},
            {0, 193},
            {1, 1},
            {1, 63},
            {1, 64},
            {1, 127},
            {1, 128},
            {5, 3},
            {5, 59},
            {5, 60},
            {5, 123},
            {5, 127},
            {5, 182},
            {5, 246},
            {5, 310},
            {5, 249},
            {63, 1},
            {63, 65},
            {63, 66},
            {63, 130}
        };

        for (final int[] range : ranges) {
            assertReverse(source, range[0], range[1]);
        }
    }

    private static void assertReverse(final long[] source, final int offset, final int length) {
        final long[] actual = source.clone();
        final long[] expected = source.clone();

        for (int i = 0; i < length; i++) {
            final int sourceBit = offset + length - 1 - i;
            final long bit = (source[sourceBit / Long.SIZE] >>> (Long.SIZE - 1 - sourceBit % Long.SIZE)) & 1L;

            final int destinationBit = offset + i;
            final int destinationLong = destinationBit / Long.SIZE;
            final long mask = 1L << (Long.SIZE - 1 - destinationBit % Long.SIZE);

            expected[destinationLong] = (expected[destinationLong] & ~mask) | (bit == 0 ? 0 : mask);
        }

        BitIlaReverse.reverse(actual, offset, length);

        assertThat(actual).containsExactly(expected);
    }
}
