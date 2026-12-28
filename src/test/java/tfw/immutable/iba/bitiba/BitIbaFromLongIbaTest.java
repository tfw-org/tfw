package tfw.immutable.iba.bitiba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.Bit;
import tfw.immutable.iba.longiba.LongIba;
import tfw.immutable.iba.longiba.LongIbaFromLongArray;

class BitIbaFromLongIbaTest {
    private static final BigInteger BIG_INTEGER_NEGATIVE_ONE = BigInteger.valueOf(-1);
    private static final BigInteger BIG_INTEGER_ZERO = BigInteger.ZERO;
    private static final BigInteger BIG_INTEGER_TEN = BigInteger.TEN;
    private static final BigInteger EIGHT = new BigInteger("8");
    private static final BigInteger SIXTY_THREE = new BigInteger("63");
    private static final BigInteger SIXTY_FOUR = new BigInteger("64");
    private static final BigInteger SIXTY_FIVE = new BigInteger("65");
    private static final BigInteger SIXTY_SIX = BigInteger.valueOf(66);
    private static final long SOURCE_WORD = 0xA5C3_69F0_1234_5678L;
    private static final long EXPECTED_WORD = 0xA500_0000_0000_0000L;

    @Test
    void parameterTest() {
        final LongIba longIba = LongIbaFromLongArray.create(new long[1]);

        assertThatThrownBy(() -> BitIbaFromLongIba.create(null, 0, BIG_INTEGER_ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("longIba (=null) == null not allowed!");
        assertThatThrownBy(() -> BitIbaFromLongIba.create(longIba, -1, BIG_INTEGER_TEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=-1) < 0 not allowed!");
        assertThatThrownBy(() -> BitIbaFromLongIba.create(longIba, 64, BIG_INTEGER_TEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=64) > 63 not allowed!");
        assertThatThrownBy(() -> BitIbaFromLongIba.create(longIba, 0, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=null) == null not allowed!");
        assertThatThrownBy(() -> BitIbaFromLongIba.create(longIba, 0, BIG_INTEGER_NEGATIVE_ONE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=-1) < 0 not allowed!");
    }

    @Test
    void closeTest() throws Exception {
        final LongIba longIba = LongIbaFromLongArray.create(new long[] {SOURCE_WORD});
        final BitIba bitIba = BitIbaFromLongIba.create(longIba, 0, BIG_INTEGER_TEN);

        bitIba.close();

        assertThatThrownBy(() -> longIba.get(new long[1], 0, BIG_INTEGER_ZERO, 1))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");
    }

    @Test
    void goodTest() throws Exception {
        final long[] expectedArray = {EXPECTED_WORD};
        final long[] actualArray = new long[1];
        final LongIba longIba = LongIbaFromLongArray.create(new long[] {SOURCE_WORD});

        try (BitIba bitIba = BitIbaFromLongIba.create(longIba, 0, BIG_INTEGER_TEN)) {
            assertThat(bitIba.lengthInBits()).isEqualTo(BIG_INTEGER_TEN);

            bitIba.get(actualArray, 0, BIG_INTEGER_ZERO, 8);

            assertThat(actualArray).isEqualTo(expectedArray);
        }
    }

    @Test
    void getNonzeroStartTest() throws Exception {
        final long source = 0x0123456789ABCDEFL;
        final long[] actualArray = new long[1];
        final LongIba longIba = LongIbaFromLongArray.create(new long[] {source});

        try (BitIba bitIba = BitIbaFromLongIba.create(longIba, 0, EIGHT.add(BigInteger.ONE))) {
            bitIba.get(actualArray, 0, BigInteger.ONE, 8);

            assertThat(actualArray).containsExactly(0x0200000000000000L);
        }
    }

    @Test
    void getAcrossLongBoundaryTest() throws Exception {
        final long[] source = {0x0123456789ABCDEFL, 0xFEDCBA9876543210L};
        final long[] actualArray = new long[1];
        final LongIba longIba = LongIbaFromLongArray.create(source);

        try (BitIba bitIba = BitIbaFromLongIba.create(longIba, 0, SIXTY_FIVE)) {
            bitIba.get(actualArray, 0, SIXTY_THREE, 2);

            assertThat(actualArray).containsExactly(0xC000000000000000L);
        }
    }

    @Test
    void getEndingAtLongBoundaryTest() throws Exception {
        final long source = 0x0123456789ABCDEFL;
        final long[] actualArray = new long[1];
        final LongIba longIba = LongIbaFromLongArray.create(new long[] {source});

        try (BitIba bitIba = BitIbaFromLongIba.create(longIba, 0, SIXTY_FOUR)) {
            bitIba.get(actualArray, 0, BigInteger.ZERO, 64);

            assertThat(actualArray).containsExactly(source);
        }
    }

    @Test
    void getAcrossLongBoundaryWithFirstLongOffsetTest() throws Exception {
        final long[] source = {0x0000000000000001L, 0x8000000000000000L};
        final long[] actualArray = new long[1];
        final LongIba longIba = LongIbaFromLongArray.create(source);

        try (BitIba bitIba = BitIbaFromLongIba.create(longIba, 63, BigInteger.valueOf(2))) {
            bitIba.get(actualArray, 0, BIG_INTEGER_ZERO, 2);

            assertThat(actualArray).containsExactly(0xC000000000000000L);
        }
    }

    @Test
    void backingCapacityTest() throws Exception {
        try (BitIba bitIba = BitIbaFromLongIba.create(LongIbaFromLongArray.create(new long[1]), 0, SIXTY_FOUR)) {
            assertThat(bitIba.lengthInBits()).isEqualTo(SIXTY_FOUR);
        }

        try (BitIba bitIba = BitIbaFromLongIba.create(LongIbaFromLongArray.create(new long[1]), 1, SIXTY_THREE)) {
            assertThat(bitIba.lengthInBits()).isEqualTo(SIXTY_THREE);
        }

        try (BitIba bitIba = BitIbaFromLongIba.create(LongIbaFromLongArray.create(new long[2]), 63, SIXTY_FIVE)) {
            assertThat(bitIba.lengthInBits()).isEqualTo(SIXTY_FIVE);
        }

        try (BitIba bitIba = BitIbaFromLongIba.create(LongIbaFromLongArray.create(new long[0]), 0, BIG_INTEGER_ZERO)) {
            assertThat(bitIba.lengthInBits()).isEqualTo(BIG_INTEGER_ZERO);
        }

        try (BitIba bitIba = BitIbaFromLongIba.create(LongIbaFromLongArray.create(new long[0]), 63, BIG_INTEGER_ZERO)) {
            assertThat(bitIba.lengthInBits()).isEqualTo(BIG_INTEGER_ZERO);
        }

        try (LongIba longIba = LongIbaFromLongArray.create(new long[1])) {
            assertThatThrownBy(() -> BitIbaFromLongIba.create(longIba, 1, SIXTY_FOUR))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("requiredLongCount (=2) > 1 not allowed!");
        }
        try (LongIba longIba = LongIbaFromLongArray.create(new long[2])) {
            assertThatThrownBy(() -> BitIbaFromLongIba.create(longIba, 63, SIXTY_SIX))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("requiredLongCount (=3) > 2 not allowed!");
        }
        try (LongIba longIba = LongIbaFromLongArray.create(new long[0])) {
            assertThatThrownBy(() -> BitIbaFromLongIba.create(longIba, 0, BigInteger.ONE))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("requiredLongCount (=1) > 0 not allowed!");
        }
    }

    @Test
    void lengthGreaterThanLongMaxValueTest() throws Exception {
        final BigInteger length = BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE);

        try (LongIba longIba = LongIbaFromLongArray.create(new long[1])) {
            assertThatThrownBy(() -> BitIbaFromLongIba.create(longIba, 0, length))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("requiredLongCount (=144115188075855872) > 1 not allowed!");
        }
    }

    @Test
    void lengthIOExceptionTest() {
        final IOException exception = new IOException("Could not determine length!");

        final LongIba longIba = new LongIba() {
            @Override
            public BigInteger length() throws IOException {
                throw exception;
            }

            @Override
            public void get(final long[] array, final int arrayOffset, final BigInteger ibaStart, final int length) {
                throw new AssertionError();
            }

            @Override
            public void close() {
                // No resources are held by this test implementation.
            }
        };

        assertThatThrownBy(() -> BitIbaFromLongIba.create(longIba, 0, BigInteger.ONE))
                .isSameAs(exception)
                .hasMessage("Could not determine length!");
    }

    @Test
    void zeroLengthDoesNotRequireBackingLengthTest() throws Exception {
        final LongIba longIba = new LongIba() {
            @Override
            public BigInteger length() throws IOException {
                throw new IOException("Could not determine length!");
            }

            @Override
            public void get(final long[] array, final int arrayOffset, final BigInteger ibaStart, final int length) {
                throw new AssertionError();
            }

            @Override
            public void close() {
                // No resources are held by this test implementation.
            }
        };

        try (BitIba bitIba = BitIbaFromLongIba.create(longIba, 63, BigInteger.ZERO)) {
            assertThat(bitIba.lengthInBits()).isEqualTo(BigInteger.ZERO);
        }
    }

    @Test
    void maxChunkLengthTest() {
        assertThat(BitIbaFromLongIba.getMaxChunkLengthInBits(0)).isEqualTo(Bit.MAX_BITS_IN_ARRAY);
        assertThat(BitIbaFromLongIba.getMaxChunkLengthInBits(1)).isEqualTo(Bit.MAX_BITS_IN_ARRAY - 64);
        assertThat(BitIbaFromLongIba.getMaxChunkLengthInBits(64)).isEqualTo(Bit.MAX_BITS_IN_ARRAY - 64);
        assertThat(BitIbaFromLongIba.getMaxChunkLengthInBits(65)).isEqualTo(Bit.MAX_BITS_IN_ARRAY - 128);
        assertThat(BitIbaFromLongIba.getMaxChunkLengthInBits(126)).isEqualTo(Bit.MAX_BITS_IN_ARRAY - 128);
    }

    @Test
    void copyChunksAcrossMultipleChunksTest() throws IOException {
        final long[] source = {
            0x0123456789ABCDEFL, 0xFEDCBA9876543210L, 0x55AA55AA55AA55AAL, 0x0F0F0F0F0F0F0F0FL, 0xA5A5A5A5A5A5A5A5L
        };
        final long[] actual = new long[3];
        final long[] expected = new long[3];
        final BigInteger sourceStartInLongs = BigInteger.ONE;
        final int sourceOffsetInBits = 5;
        final long lengthInBits = 160;

        for (int i = 0; i < lengthInBits; i++) {
            final long sourceBitIndex = sourceStartInLongs.longValueExact() * Long.SIZE + sourceOffsetInBits + i;
            final long bit =
                    (source[(int) (sourceBitIndex / Long.SIZE)] >>> (Long.SIZE - 1 - sourceBitIndex % Long.SIZE)) & 1L;

            if (bit != 0) {
                final int destinationLongIndex = i / Long.SIZE;
                final int destinationBitOffset = i % Long.SIZE;
                expected[destinationLongIndex] |= 1L << (Long.SIZE - 1 - destinationBitOffset);
            }
        }

        try (LongIba longIba = LongIbaFromLongArray.create(source)) {
            BitIbaFromLongIba.copyChunks(
                    longIba, actual, 0, sourceStartInLongs, sourceOffsetInBits, lengthInBits, Long.SIZE);
        }

        assertThat(actual).containsExactly(expected);
    }
}
