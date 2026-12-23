package tfw.immutable.ila.bitila;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import tfw.immutable.Bit;

final class BitIlaUtilTest {
    private static final BitIlaUtil.BitFunction VALIDATION_ONLY_BIT_FUNCTION = new BitIlaUtil.BitFunction() {
        @Override
        public void partialLong(
                long[] left, long leftOffsetInBits, long[] right, long rightOffsetInBits, long lengthInBits) {
            throw new UnsupportedOperationException("Bit function should not be invoked");
        }

        @Override
        public void forwardAlignedFullLongs(
                long[] left, int leftOffsetInLongs, long[] right, int rightOffsetInLongs, int lengthInLongs) {
            throw new UnsupportedOperationException("Bit function should not be invoked");
        }

        @Override
        public void forwardMisalignedFullLongs(
                long[] left,
                int leftOffsetInLongs,
                long[] right,
                int rightOffsetInLongs,
                int lengthInLongs,
                int rightOffsetMod64) {
            throw new UnsupportedOperationException("Bit function should not be invoked");
        }

        @Override
        public void reverseAlignedFullLongs(
                long[] left, int leftOffsetInLongs, long[] right, int rightOffsetInLongs, int lengthInLongs) {
            throw new UnsupportedOperationException("Bit function should not be invoked");
        }

        @Override
        public void reverseMisalignedFullLongs(
                long[] left,
                int leftOffsetInLongs,
                long[] right,
                int rightOffsetInLongs,
                int lengthInLongs,
                int rightOffsetMod64) {
            throw new UnsupportedOperationException("Bit function should not be invoked");
        }
    };

    @Test
    void getPartialLongArgumentsTest() {
        assertThatThrownBy(() -> BitIlaUtil.getPartialLong(null, 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaUtil.getPartialLong(new long[1], -1, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaUtil.getPartialLong(new long[1], 0, -1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaUtil.getPartialLong(new long[1], 32, 33))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaUtil.getPartialLong(new long[1], Long.MAX_VALUE, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("offsetInBits (=9223372036854775807) > arrayLengthInBits (=64) not allowed!");
    }

    @Test
    void getPartialLongExactBoundaryTest() {
        final long value = 0x0123456789ABCDEFL;

        assertThat(BitIlaUtil.getPartialLong(new long[] {value}, 0, Long.SIZE)).isEqualTo(value);
    }

    @Test
    void getPartialLongZeroLengthAtEndTest() {
        assertThat(BitIlaUtil.getPartialLong(new long[] {0L}, Long.SIZE, 0)).isZero();
    }

    @Test
    void setPartialLongArgumentsTest() {
        assertThatThrownBy(() -> BitIlaUtil.setPartialLong(null, 0, 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaUtil.setPartialLong(new long[1], -1, 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaUtil.setPartialLong(new long[1], 0, 0, -1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaUtil.setPartialLong(new long[1], 0, 0, Long.SIZE + 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BitIlaUtil.setPartialLong(new long[2], 0, 0, Long.SIZE + 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=65) > 64 not allowed!");
        assertThatThrownBy(() -> BitIlaUtil.setPartialLong(new long[1], Long.MAX_VALUE, 0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("offsetInBits (=9223372036854775807) > arrayLengthInBits (=64) not allowed!");
        assertThatThrownBy(() -> BitIlaUtil.setPartialLong(new long[1], Long.SIZE - 1, 0, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=2) > 1 not allowed!");
    }

    @Test
    void copyExactArrayLengthTest() {
        final long value = 0x0123456789ABCDEFL;
        final long[] actual = new long[1];

        BitIlaUtil.copy(actual, 0, new long[] {value}, 0, Long.SIZE);

        assertThat(actual).containsExactly(value);
    }

    @Test
    void getPartialLongLengthTooLargeTest() {
        assertThatThrownBy(() -> BitIlaUtil.getPartialLong(new long[2], 0, Long.SIZE + 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void copyOverlappingReverseWithPartialLongTest() {
        final long[] actual = {0x0123456789ABCDEFL, 0xFEDCBA9876543210L};
        final long[] expected = actual.clone();

        for (int i = 64; i >= 0; i--) {
            BitIlaUtil.setBit(expected, i + 1, BitIlaUtil.getBit(actual, i));
        }

        BitIlaUtil.copy(actual, 1, actual, 0, 65);

        assertThat(actual).containsExactly(expected);
    }

    @Test
    void copyOverlappingReverseAtLongBoundaryTest() {
        final long[] actual = {0x0123456789ABCDEFL, 0xFEDCBA9876543210L};
        final long[] expected = actual.clone();

        for (int i = 63; i >= 0; i--) {
            BitIlaUtil.setBit(expected, i + 1, BitIlaUtil.getBit(actual, i));
        }

        BitIlaUtil.copy(actual, 1, actual, 0, 64);

        assertThat(actual).containsExactly(expected);
    }

    @Test
    void copyForwardWithTrailingPartialLongTest() {
        final long[] source = {0x0123456789ABCDEFL, 0xFEDCBA9876543210L};
        final long[] actual = new long[2];

        BitIlaUtil.copy(actual, 0, source, 0, 65);

        assertThat(actual).containsExactly(source[0], source[1] & Long.MIN_VALUE);
    }

    @Test
    void copyForwardWithZeroTrailingPartialTest() {
        final long[] left = new long[1];
        final long[] right = new long[1];
        final int[] partialLongCalls = {0};
        final int[] forwardAlignedFullLongCalls = {0};

        final BitIlaUtil.BitFunction bitFunction = new BitIlaUtil.BitFunction() {
            @Override
            public void partialLong(
                    long[] left, long leftOffsetInBits, long[] right, long rightOffsetInBits, long lengthInBits) {
                partialLongCalls[0]++;
            }

            @Override
            public void forwardAlignedFullLongs(
                    long[] left, int leftOffsetInLongs, long[] right, int rightOffsetInLongs, int lengthInLongs) {
                forwardAlignedFullLongCalls[0]++;
            }

            @Override
            public void forwardMisalignedFullLongs(
                    long[] left,
                    int leftOffsetInLongs,
                    long[] right,
                    int rightOffsetInLongs,
                    int lengthInLongs,
                    int rightOffsetMod64) {
                throw new UnsupportedOperationException("Forward misaligned copying is not expected in this test");
            }

            @Override
            public void reverseAlignedFullLongs(
                    long[] left, int leftOffsetInLongs, long[] right, int rightOffsetInLongs, int lengthInLongs) {
                throw new UnsupportedOperationException("Reverse aligned copying is not expected in this test");
            }

            @Override
            public void reverseMisalignedFullLongs(
                    long[] left,
                    int leftOffsetInLongs,
                    long[] right,
                    int rightOffsetInLongs,
                    int lengthInLongs,
                    int rightOffsetMod64) {
                throw new UnsupportedOperationException("Reverse misaligned copying is not expected in this test");
            }
        };

        BitIlaUtil.performBitFunction(bitFunction, left, 0, right, 0, Long.SIZE);

        assertThat(forwardAlignedFullLongCalls[0]).isEqualTo(1);
        assertThat(partialLongCalls[0]).isZero();
    }

    @Test
    void copyOverlappingReverseWithZeroLeadingPartialTest() {
        final long[] array = new long[3];
        final int[] partialLongCalls = {0};
        final int[] reverseAlignedFullLongCalls = {0};

        final BitIlaUtil.BitFunction bitFunction = new BitIlaUtil.BitFunction() {
            @Override
            public void partialLong(
                    long[] left, long leftOffsetInBits, long[] right, long rightOffsetInBits, long lengthInBits) {
                partialLongCalls[0]++;
            }

            @Override
            public void forwardAlignedFullLongs(
                    long[] left, int leftOffsetInLongs, long[] right, int rightOffsetInLongs, int lengthInLongs) {
                throw new UnsupportedOperationException("Forward aligned copying is not expected in this test");
            }

            @Override
            public void forwardMisalignedFullLongs(
                    long[] left,
                    int leftOffsetInLongs,
                    long[] right,
                    int rightOffsetInLongs,
                    int lengthInLongs,
                    int rightOffsetMod64) {
                throw new UnsupportedOperationException("Forward misaligned copying is not expected in this test");
            }

            @Override
            public void reverseAlignedFullLongs(
                    long[] left, int leftOffsetInLongs, long[] right, int rightOffsetInLongs, int lengthInLongs) {
                reverseAlignedFullLongCalls[0]++;
            }

            @Override
            public void reverseMisalignedFullLongs(
                    long[] left,
                    int leftOffsetInLongs,
                    long[] right,
                    int rightOffsetInLongs,
                    int lengthInLongs,
                    int rightOffsetMod64) {
                throw new UnsupportedOperationException("Reverse misaligned copying is not expected in this test");
            }
        };

        BitIlaUtil.performBitFunction(bitFunction, array, 64, array, 0, 128);

        assertThat(reverseAlignedFullLongCalls[0]).isEqualTo(1);
        assertThat(partialLongCalls[0]).isZero();
    }

    @Test
    void copyWithExtremeLeftOffsetTest() {
        assertThatThrownBy(() -> BitIlaUtil.copy(new long[1], Long.MAX_VALUE, new long[1], 0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("leftOffsetInBits (=9223372036854775807) > leftLengthInBits (=64) not allowed!");
    }

    @Test
    void copyWithExtremeRightOffsetTest() {
        assertThatThrownBy(() -> BitIlaUtil.copy(new long[1], 0, new long[1], Long.MAX_VALUE, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("rightOffsetInBits (=9223372036854775807) > rightLengthInBits (=64) not allowed!");
    }

    @Test
    void copyEndingAtArrayBoundaryTest() {
        final long[] source = {1L};
        final long[] actual = {0L};

        BitIlaUtil.copy(actual, Long.SIZE - 1, source, Long.SIZE - 1, 1);

        assertThat(actual).containsExactly(1L);
    }

    @Test
    void copyWithLeftOffsetBeyondArrayTest() {
        assertThatThrownBy(() -> BitIlaUtil.copy(new long[1], 65, new long[1], 0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("leftOffsetInBits (=65) > leftLengthInBits (=64) not allowed!");
    }

    @Test
    void copyWithInsufficientLeftCapacityTest() {
        assertThatThrownBy(() -> BitIlaUtil.copy(new long[1], 63, new long[1], 0, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=2) > 1 not allowed!");
    }

    @Test
    void copyWithRightOffsetBeyondArrayTest() {
        assertThatThrownBy(() -> BitIlaUtil.copy(new long[1], 0, new long[1], 65, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("rightOffsetInBits (=65) > rightLengthInBits (=64) not allowed!");
    }

    @Test
    void copyWithInsufficientRightCapacityTest() {
        assertThatThrownBy(() -> BitIlaUtil.copy(new long[1], 0, new long[1], 63, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=2) > 1 not allowed!");
    }

    @Test
    void performBitFunctionWithInsufficientLeftCapacityTest() {
        assertThatThrownBy(() -> BitIlaUtil.performBitFunction(
                        VALIDATION_ONLY_BIT_FUNCTION, new long[1], Long.SIZE - 1, new long[1], 0, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=2) > 1 not allowed!");
    }

    @Test
    void performBitFunctionWithInsufficientRightCapacityTest() {
        assertThatThrownBy(() -> BitIlaUtil.performBitFunction(
                        VALIDATION_ONLY_BIT_FUNCTION, new long[1], 0, new long[1], Long.SIZE - 1, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=2) > 1 not allowed!");
    }

    @Test
    void performBitFunctionRejectsLengthAboveMaximumTest() {
        assertThatThrownBy(() -> BitIlaUtil.performBitFunction(
                        VALIDATION_ONLY_BIT_FUNCTION, new long[1], 0, new long[1], 0, Bit.MAX_BITS_IN_ARRAY + 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=" + (Bit.MAX_BITS_IN_ARRAY + 1) + ") > MAX_BITS_IN_ARRAY (="
                        + Bit.MAX_BITS_IN_ARRAY + ") not allowed!");
    }

    @Test
    void validateArrayLengthTest() {
        final int maxArrayLength = (int) (Bit.MAX_BITS_IN_ARRAY / Long.SIZE);

        assertThat(BitIlaUtil.validateArrayLength(maxArrayLength, "array.length"))
                .isEqualTo(maxArrayLength);

        assertThatThrownBy(() -> BitIlaUtil.validateArrayLength(maxArrayLength + 1, "array.length"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array.length (=" + (maxArrayLength + 1) + ") > " + maxArrayLength + " not allowed!");
    }
}
