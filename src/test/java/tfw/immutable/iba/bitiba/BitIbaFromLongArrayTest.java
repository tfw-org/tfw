package tfw.immutable.iba.bitiba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.Bit;

final class BitIbaFromLongArrayTest {
    private static final BigInteger NEGATIVE_ONE = BigInteger.valueOf(-1);
    private static final BigInteger ZERO = BigInteger.ZERO;
    private static final BigInteger TEN = BigInteger.TEN;
    private static final BigInteger EIGHT = BigInteger.valueOf(8);
    private static final BigInteger SIXTY_THREE = BigInteger.valueOf(63);
    private static final BigInteger SIXTY_FOUR = BigInteger.valueOf(64);
    private static final BigInteger SIXTY_FIVE = BigInteger.valueOf(65);
    private static final BigInteger SIXTY_SIX = BigInteger.valueOf(66);

    @Test
    void parameterTest() {
        assertThatThrownBy(() -> BitIbaFromLongArray.create(null, 0, ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array == null not allowed!");

        assertThatThrownBy(() -> BitIbaFromLongArray.create(new long[1], -1, TEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=-1) < 0 not allowed!");

        assertThatThrownBy(() -> BitIbaFromLongArray.create(new long[1], 64, TEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=64) > 63 not allowed!");

        assertThatThrownBy(() -> BitIbaFromLongArray.create(new long[1], 0, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=null) == null not allowed!");

        assertThatThrownBy(() -> BitIbaFromLongArray.create(new long[1], 0, NEGATIVE_ONE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=-1) < 0 not allowed!");
    }

    @Test
    void goodTest() throws Exception {
        final long[] expected = {0xA500000000000000L};
        final long[] actual = new long[1];

        try (BitIba bitIba = BitIbaFromLongArray.create(new long[] {0xA5C369F012345678L}, 0, TEN)) {
            assertThat(bitIba.lengthInBits()).isEqualTo(TEN);

            bitIba.get(actual, 0, ZERO, 8);

            assertThat(actual).isEqualTo(expected);
        }
    }

    @Test
    void getNonzeroStartTest() throws Exception {
        final long[] actual = new long[1];

        try (BitIba bitIba =
                BitIbaFromLongArray.create(new long[] {0x0123456789ABCDEFL}, 0, EIGHT.add(BigInteger.ONE))) {
            bitIba.get(actual, 0, BigInteger.ONE, 8);

            assertThat(actual).containsExactly(0x0200000000000000L);
        }
    }

    @Test
    void getAcrossLongBoundaryTest() throws Exception {
        final long[] actual = new long[1];

        try (BitIba bitIba =
                BitIbaFromLongArray.create(new long[] {0x0123456789ABCDEFL, 0xFEDCBA9876543210L}, 0, SIXTY_FIVE)) {
            bitIba.get(actual, 0, SIXTY_THREE, 2);

            assertThat(actual).containsExactly(0xC000000000000000L);
        }
    }

    @Test
    void getAcrossLongBoundaryWithFirstLongOffsetTest() throws Exception {
        final long[] actual = new long[1];

        try (BitIba bitIba = BitIbaFromLongArray.create(
                new long[] {0x0000000000000001L, 0x8000000000000000L}, 63, BigInteger.valueOf(2))) {
            bitIba.get(actual, 0, ZERO, 2);

            assertThat(actual).containsExactly(0xC000000000000000L);
        }
    }

    @Test
    void backingCapacityTest() throws Exception {
        try (BitIba bitIba = BitIbaFromLongArray.create(new long[1], 0, SIXTY_FOUR)) {
            assertThat(bitIba.lengthInBits()).isEqualTo(SIXTY_FOUR);
        }

        try (BitIba bitIba = BitIbaFromLongArray.create(new long[1], 1, SIXTY_THREE)) {
            assertThat(bitIba.lengthInBits()).isEqualTo(SIXTY_THREE);
        }

        try (BitIba bitIba = BitIbaFromLongArray.create(new long[2], 63, SIXTY_FIVE)) {
            assertThat(bitIba.lengthInBits()).isEqualTo(SIXTY_FIVE);
        }

        try (BitIba bitIba = BitIbaFromLongArray.create(new long[0], 0, ZERO)) {
            assertThat(bitIba.lengthInBits()).isEqualTo(ZERO);
        }

        try (BitIba bitIba = BitIbaFromLongArray.create(new long[0], 63, ZERO)) {
            assertThat(bitIba.lengthInBits()).isEqualTo(ZERO);
        }

        assertThatThrownBy(() -> BitIbaFromLongArray.create(new long[1], 1, SIXTY_FOUR))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("requiredLongCount (=2) > 1 not allowed!");

        assertThatThrownBy(() -> BitIbaFromLongArray.create(new long[2], 63, SIXTY_SIX))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("requiredLongCount (=3) > 2 not allowed!");

        assertThatThrownBy(() -> BitIbaFromLongArray.create(new long[0], 0, BigInteger.ONE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("requiredLongCount (=1) > 0 not allowed!");
    }

    @Test
    void lengthGreaterThanLongMaxValueTest() {
        final BigInteger length = BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE);

        assertThatThrownBy(() -> BitIbaFromLongArray.create(new long[1], 0, length))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("requiredLongCount (=144115188075855872) > 1 not allowed!");
    }

    @Test
    void maxChunkLengthTest() {
        assertThat(BitIbaFromLongIba.getMaxChunkLengthInBits(0)).isEqualTo(Bit.MAX_BITS_IN_ARRAY);
        assertThat(BitIbaFromLongIba.getMaxChunkLengthInBits(1)).isEqualTo(Bit.MAX_BITS_IN_ARRAY - 64);
        assertThat(BitIbaFromLongIba.getMaxChunkLengthInBits(64)).isEqualTo(Bit.MAX_BITS_IN_ARRAY - 64);
        assertThat(BitIbaFromLongIba.getMaxChunkLengthInBits(65)).isEqualTo(Bit.MAX_BITS_IN_ARRAY - 128);
        assertThat(BitIbaFromLongIba.getMaxChunkLengthInBits(126)).isEqualTo(Bit.MAX_BITS_IN_ARRAY - 128);
    }
}
