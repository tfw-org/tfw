package tfw.immutable.iba.bitiba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.ila.longila.LongIla;
import tfw.immutable.ila.longila.LongIlaFromArray;

final class BitIbaFromLongIlaTest {
    private static final BigInteger ZERO = BigInteger.ZERO;
    private static final BigInteger TEN = BigInteger.TEN;
    private static final BigInteger SIXTY_FIVE = BigInteger.valueOf(65);

    @Test
    void parameterTest() {
        assertThatThrownBy(() -> BitIbaFromLongIla.create(null, 0, ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ila (=null) == null not allowed!");

        final LongIla negativeOffsetLongIla = LongIlaFromArray.create(new long[1]);
        assertThatThrownBy(() -> BitIbaFromLongIla.create(negativeOffsetLongIla, -1, TEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=-1) < 0 not allowed!");

        final LongIla excessiveOffsetLongIla = LongIlaFromArray.create(new long[1]);
        assertThatThrownBy(() -> BitIbaFromLongIla.create(excessiveOffsetLongIla, 64, TEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=64) > 63 not allowed!");

        final LongIla nullLengthLongIla = LongIlaFromArray.create(new long[1]);
        assertThatThrownBy(() -> BitIbaFromLongIla.create(nullLengthLongIla, 0, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=null) == null not allowed!");

        final BigInteger negativeOne = BigInteger.valueOf(-1);
        final LongIla negativeLengthLongIla = LongIlaFromArray.create(new long[1]);
        assertThatThrownBy(() -> BitIbaFromLongIla.create(negativeLengthLongIla, 0, negativeOne))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=-1) < 0 not allowed!");
    }

    @Test
    void createAndGetTest() throws Exception {
        final long[] actual = new long[1];

        try (BitIba bitIba = BitIbaFromLongIla.create(
                LongIlaFromArray.create(new long[] {0x0123456789ABCDEFL, 0xFEDCBA9876543210L}), 0, SIXTY_FIVE)) {
            assertThat(bitIba.lengthInBits()).isEqualTo(SIXTY_FIVE);

            bitIba.get(actual, 0, BigInteger.valueOf(63), 2);

            assertThat(actual).containsExactly(0xC000000000000000L);
        }
    }

    @Test
    void closeTest() throws Exception {
        final LongIla longIla = LongIlaFromArray.create(new long[] {0x0123456789ABCDEFL});
        final BitIba bitIba = BitIbaFromLongIla.create(longIla, 0, TEN);

        bitIba.close();

        assertThatThrownBy(longIla::length)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");
    }

    @Test
    void failedCreationClosesLongIlaTest() {
        final LongIla longIla = LongIlaFromArray.create(new long[] {0x0123456789ABCDEFL});

        assertThatThrownBy(() -> BitIbaFromLongIla.create(longIla, -1, TEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=-1) < 0 not allowed!");

        assertThatThrownBy(longIla::length)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");
    }

    @Test
    void failedCreationPreservesIOExceptionTest() {
        final IOException expected = new IOException("length failed");

        final LongIla longIla = new LongIla() {
            @Override
            public long length() throws IOException {
                throw expected;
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

        assertThatThrownBy(() -> BitIbaFromLongIla.create(longIla, 0, BigInteger.ONE))
                .isSameAs(expected)
                .hasMessage("length failed");
    }

    @Test
    void failedCreationSuppressesCloseExceptionTest() {
        final IOException closeException = new IOException("close failed");

        final LongIla longIla = new LongIla() {
            @Override
            public long length() {
                return 0;
            }

            @Override
            public void get(final long[] array, final int arrayOffset, final long ilaStart, final int length) {
                throw new AssertionError();
            }

            @Override
            public void close() throws IOException {
                throw closeException;
            }
        };

        assertThatThrownBy(() -> BitIbaFromLongIla.create(longIla, -1, TEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=-1) < 0 not allowed!")
                .satisfies(exception -> assertThat(exception.getSuppressed()).containsExactly(closeException));
    }
}
