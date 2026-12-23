package tfw.immutable.ila.bitila;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import tfw.immutable.Bit;
import tfw.immutable.ila.longila.LongIla;
import tfw.immutable.ila.longila.LongIlaFromArray;

final class BitIlaFromLongIlaTest {
    @Test
    void createArgumentsTest() {
        final LongIla longIla = LongIlaFromArray.create(new long[0]);

        assertThatThrownBy(() -> BitIlaFromLongIla.create(null, 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFromLongIla.create(longIla, -1, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFromLongIla.create(longIla, 64, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaFromLongIla.create(longIla, 0, -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getArgumentsTest() throws IOException {
        final LongIla longIla = LongIlaFromArray.create(new long[1]);

        BitIlaCheck.checkGetArguments(BitIlaFromLongIla.create(longIla, 0, 64));
    }

    @Test
    void exhaustiveTest() throws IOException {
        final int numberOfLongs = 3;
        final long[] originalLongs = new long[numberOfLongs];
        final long[] expectedLongs = new long[numberOfLongs];

        for (int length = 0; length < originalLongs.length * Long.SIZE; length++) {
            for (int j = 0; j < expectedLongs.length * Long.SIZE; j++) {
                BitIlaUtil.setBit(expectedLongs, j, j < length ? 1 : 0);
            }

            for (int start = 0; start < Long.SIZE - length; start++) {
                for (int j = 0; j < originalLongs.length * Long.SIZE; j++) {
                    BitIlaUtil.setBit(originalLongs, j, start <= j && j < start + length ? 1 : 0);
                }

                final LongIla longIla = LongIlaFromArray.create(originalLongs);
                final BitIla bitIla = BitIlaFromLongIla.create(longIla, start, length);

                assertThat(bitIla.lengthInBits()).isEqualTo(length);

                final long[] actualLongs = new long[numberOfLongs + 1];
                final long[] modExpectedLongs = new long[numberOfLongs + 1];

                for (int getLength = 1; getLength <= length; getLength++) {
                    for (int getOffset = 0; getOffset < Long.SIZE; getOffset++) {
                        for (int getStart = 0; getStart < bitIla.lengthInBits() - getLength; getStart++) {
                            Arrays.fill(modExpectedLongs, 0);
                            Arrays.fill(actualLongs, 0);

                            BitIlaUtil.copy(modExpectedLongs, getOffset, expectedLongs, getStart, getLength);
                            bitIla.get(actualLongs, getOffset, getStart, getLength);

                            assertThat(actualLongs).isEqualTo(modExpectedLongs);
                        }
                    }
                }
            }
        }
    }

    @Test
    void getEndingAtLongBoundaryTest() throws IOException {
        final long source = 0x0123456789ABCDEFL;
        final long[] actualArray = new long[1];
        final LongIla longIla = LongIlaFromArray.create(new long[] {source});

        try (BitIla bitIla = BitIlaFromLongIla.create(longIla, 0, Long.SIZE)) {
            bitIla.get(actualArray, 0, 0, Long.SIZE);

            assertThat(actualArray).containsExactly(source);
        }
    }

    @Test
    void getAcrossLongBoundaryWithNonzeroStartTest() throws IOException {
        final long[] source = {0x0000000000000001L, 0x8000000000000000L};
        final long[] actualArray = new long[1];
        final LongIla longIla = LongIlaFromArray.create(source);

        try (BitIla bitIla = BitIlaFromLongIla.create(longIla, 0, 128)) {
            bitIla.get(actualArray, 0, 63, 2);

            assertThat(actualArray).containsExactly(0xC000000000000000L);
        }
    }

    @Test
    void getExceedingDestinationArrayTest() throws IOException {
        final LongIla longIla = LongIlaFromArray.create(new long[] {0L});

        try (BitIla bitIla = BitIlaFromLongIla.create(longIla, 0, Long.SIZE)) {
            assertThatThrownBy(() -> bitIla.get(new long[1], 1, 0, Long.SIZE))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("length (=64) > 63 not allowed!");
        }
    }

    @Test
    void getWithExtremeDestinationOffsetTest() throws IOException {
        final LongIla longIla = LongIlaFromArray.create(new long[] {0L});

        try (BitIla bitIla = BitIlaFromLongIla.create(longIla, 0, Long.SIZE)) {
            assertThatThrownBy(() -> bitIla.get(new long[1], Long.MAX_VALUE, 0, 1))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    void getEndingAtDestinationArrayBoundaryTest() throws IOException {
        final long[] source = {0L, 1L};
        final long[] actual = new long[2];
        final LongIla longIla = LongIlaFromArray.create(source);

        try (BitIla bitIla = BitIlaFromLongIla.create(longIla, 0, 128)) {
            bitIla.get(actual, 127, 127, 1);

            assertThat(actual).containsExactly(0L, 1L);
        }
    }

    @Test
    void getWithDestinationOffsetBeyondArrayTest() throws IOException {
        final LongIla longIla = LongIlaFromArray.create(new long[] {0L});

        try (BitIla bitIla = BitIlaFromLongIla.create(longIla, 0, Long.SIZE)) {
            assertThatThrownBy(() -> bitIla.get(new long[1], 65, 0, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("offset (=65) > arrayLengthInBits (=64) not allowed!");
        }
    }

    @Test
    void backingCapacityTest() throws IOException {
        try (BitIla bitIla = BitIlaFromLongIla.create(LongIlaFromArray.create(new long[1]), 0, 64)) {
            assertThat(bitIla.lengthInBits()).isEqualTo(64);
        }

        try (BitIla bitIla = BitIlaFromLongIla.create(LongIlaFromArray.create(new long[1]), 1, 63)) {
            assertThat(bitIla.lengthInBits()).isEqualTo(63);
        }

        try (BitIla bitIla = BitIlaFromLongIla.create(LongIlaFromArray.create(new long[2]), 63, 65)) {
            assertThat(bitIla.lengthInBits()).isEqualTo(65);
        }

        try (BitIla bitIla = BitIlaFromLongIla.create(LongIlaFromArray.create(new long[0]), 0, 0)) {
            assertThat(bitIla.lengthInBits()).isZero();
        }

        try (BitIla bitIla = BitIlaFromLongIla.create(LongIlaFromArray.create(new long[0]), 63, 0)) {
            assertThat(bitIla.lengthInBits()).isZero();
        }

        try (LongIla longIla = LongIlaFromArray.create(new long[1])) {
            assertThatThrownBy(() -> BitIlaFromLongIla.create(longIla, 1, 64))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        try (LongIla longIla = LongIlaFromArray.create(new long[2])) {
            assertThatThrownBy(() -> BitIlaFromLongIla.create(longIla, 63, 66))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        try (LongIla longIla = LongIlaFromArray.create(new long[0])) {
            assertThatThrownBy(() -> BitIlaFromLongIla.create(longIla, 0, 1))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    void lengthIOExceptionTest() {
        final IOException cause = new IOException("Could not determine length!");

        final LongIla longIla = new LongIla() {
            @Override
            public long length() throws IOException {
                throw cause;
            }

            @Override
            public void get(final long[] array, final int arrayOffset, final long ilaStart, final int length) {
                throw new AssertionError();
            }

            @Override
            public void close() {
                // No resources are held by this test implementation.
            }
        };

        assertThatThrownBy(() -> BitIlaFromLongIla.create(longIla, 0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Could not get longIla length!")
                .hasCause(cause);
    }

    @Test
    void zeroLengthDoesNotRequireBackingLengthTest() throws IOException {
        final LongIla longIla = new LongIla() {
            @Override
            public long length() throws IOException {
                throw new IOException("Could not determine length!");
            }

            @Override
            public void get(final long[] array, final int arrayOffset, final long ilaStart, final int length) {
                throw new AssertionError();
            }

            @Override
            public void close() {
                // No resources are held by this test implementation.
            }
        };

        try (BitIla bitIla = BitIlaFromLongIla.create(longIla, 63, 0)) {
            assertThat(bitIla.lengthInBits()).isZero();
        }
    }

    @Test
    void maxChunkLengthTest() {
        assertThat(BitIlaFromLongIla.getMaxChunkLengthInBits(0)).isEqualTo(Bit.MAX_BITS_IN_ARRAY);
        assertThat(BitIlaFromLongIla.getMaxChunkLengthInBits(1)).isEqualTo(Bit.MAX_BITS_IN_ARRAY - 64);
        assertThat(BitIlaFromLongIla.getMaxChunkLengthInBits(64)).isEqualTo(Bit.MAX_BITS_IN_ARRAY - 64);
        assertThat(BitIlaFromLongIla.getMaxChunkLengthInBits(65)).isEqualTo(Bit.MAX_BITS_IN_ARRAY - 128);
        assertThat(BitIlaFromLongIla.getMaxChunkLengthInBits(126)).isEqualTo(Bit.MAX_BITS_IN_ARRAY - 128);
    }

    @Test
    void copyChunksAcrossMultipleChunksTest() throws IOException {
        final long[] source = {
            0x0123456789ABCDEFL, 0xFEDCBA9876543210L, 0x55AA55AA55AA55AAL, 0x0F0F0F0F0F0F0F0FL, 0xA5A5A5A5A5A5A5A5L
        };
        final long[] actual = new long[3];
        final long[] expected = new long[3];
        final long sourceStartInLongs = 1;
        final int sourceOffsetInBits = 5;
        final long lengthInBits = 160;

        for (int i = 0; i < lengthInBits; i++) {
            final long sourceBitIndex = sourceStartInLongs * Long.SIZE + sourceOffsetInBits + i;
            final long bit =
                    (source[(int) (sourceBitIndex / Long.SIZE)] >>> (Long.SIZE - 1 - sourceBitIndex % Long.SIZE)) & 1L;

            if (bit != 0) {
                final int destinationLongIndex = i / Long.SIZE;
                final int destinationBitOffset = i % Long.SIZE;
                expected[destinationLongIndex] |= 1L << (Long.SIZE - 1 - destinationBitOffset);
            }
        }

        try (LongIla longIla = LongIlaFromArray.create(source)) {
            BitIlaFromLongIla.copyChunks(
                    longIla, actual, 0, sourceStartInLongs, sourceOffsetInBits, lengthInBits, Long.SIZE);
        }

        assertThat(actual).containsExactly(expected);
    }
}
