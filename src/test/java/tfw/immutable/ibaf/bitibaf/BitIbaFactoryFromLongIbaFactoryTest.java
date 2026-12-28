package tfw.immutable.ibaf.bitibaf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.iba.bitiba.BitIba;
import tfw.immutable.iba.longiba.LongIba;
import tfw.immutable.iba.longiba.LongIbaFromLongArray;
import tfw.immutable.ibaf.longibaf.LongIbaFactory;
import tfw.immutable.ibaf.longibaf.LongIbaFactoryFromLongArray;

final class BitIbaFactoryFromLongIbaFactoryTest {
    private static final BigInteger NEGATIVE_ONE = BigInteger.valueOf(-1);
    private static final BigInteger ZERO = BigInteger.ZERO;
    private static final BigInteger TEN = BigInteger.TEN;
    private static final BigInteger SIXTY_FIVE = BigInteger.valueOf(65);

    @Test
    void argumentTest() {
        assertThatThrownBy(() -> BitIbaFactoryFromLongIbaFactory.create(null, 0, TEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("longIbaFactory (=null) == null not allowed!");
    }

    @Test
    void parameterTest() {
        final LongIbaFactory longIbaFactory = LongIbaFactoryFromLongArray.create(new long[2]);

        final BitIbaFactory negativeOffsetFactory = BitIbaFactoryFromLongIbaFactory.create(longIbaFactory, -1, TEN);

        assertThatThrownBy(negativeOffsetFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=-1) < 0 not allowed!");

        final BitIbaFactory excessiveOffsetFactory = BitIbaFactoryFromLongIbaFactory.create(longIbaFactory, 64, TEN);

        assertThatThrownBy(excessiveOffsetFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=64) > 63 not allowed!");

        final BitIbaFactory nullLengthFactory = BitIbaFactoryFromLongIbaFactory.create(longIbaFactory, 0, null);

        assertThatThrownBy(nullLengthFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=null) == null not allowed!");

        final BitIbaFactory negativeLengthFactory =
                BitIbaFactoryFromLongIbaFactory.create(longIbaFactory, 0, NEGATIVE_ONE);

        assertThatThrownBy(negativeLengthFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=-1) < 0 not allowed!");
    }

    @Test
    void createTest() throws Exception {
        final long[] source = {0x0123456789ABCDEFL, 0xFEDCBA9876543210L};
        final long[] actual = new long[1];

        final LongIbaFactory longIbaFactory = LongIbaFactoryFromLongArray.create(source);
        final BitIbaFactory bitIbaFactory = BitIbaFactoryFromLongIbaFactory.create(longIbaFactory, 0, SIXTY_FIVE);

        try (BitIba first = bitIbaFactory.create();
                BitIba second = bitIbaFactory.create()) {
            assertThat(first).isNotSameAs(second);
            assertThat(first.lengthInBits()).isEqualTo(SIXTY_FIVE);

            first.get(actual, 0, BigInteger.valueOf(63), 2);

            assertThat(actual).containsExactly(0xC000000000000000L);

            assertThat(second.lengthInBits()).isEqualTo(SIXTY_FIVE);

            second.get(actual, 0, BigInteger.valueOf(63), 2);

            assertThat(actual).containsExactly(0xC000000000000000L);
        }
    }

    @Test
    void closeTest() throws Exception {
        final LongIba[] createdLongIba = new LongIba[1];

        final LongIbaFactory longIbaFactory = () -> {
            createdLongIba[0] = LongIbaFromLongArray.create(new long[] {0x0123456789ABCDEFL});
            return createdLongIba[0];
        };

        final BitIba bitIba =
                BitIbaFactoryFromLongIbaFactory.create(longIbaFactory, 0, TEN).create();

        bitIba.close();

        assertThatThrownBy(() -> createdLongIba[0].get(new long[1], 0, ZERO, 1))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");
    }

    @Test
    void failedCreateClosesLongIbaTest() {
        final LongIba[] createdLongIba = new LongIba[1];

        final LongIbaFactory longIbaFactory = () -> {
            createdLongIba[0] = LongIbaFromLongArray.create(new long[] {0x0123456789ABCDEFL});
            return createdLongIba[0];
        };

        final BitIbaFactory bitIbaFactory = BitIbaFactoryFromLongIbaFactory.create(longIbaFactory, -1, TEN);

        assertThatThrownBy(bitIbaFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=-1) < 0 not allowed!");

        assertThatThrownBy(() -> createdLongIba[0].get(new long[1], 0, ZERO, 1))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");
    }

    @Test
    void failedCreateWithIOExceptionClosesLongIbaTest() {
        final LongIba delegate = LongIbaFromLongArray.create(new long[] {0x0123456789ABCDEFL});
        final IOException lengthException = new IOException("length failed");

        final LongIba longIba = new LongIba() {
            @Override
            public BigInteger length() throws IOException {
                throw lengthException;
            }

            @Override
            public void get(final long[] array, final int arrayOffset, final BigInteger ibaStart, final int length)
                    throws IOException {
                delegate.get(array, arrayOffset, ibaStart, length);
            }

            @Override
            public void close() throws IOException {
                delegate.close();
            }
        };

        final LongIbaFactory longIbaFactory = () -> longIba;
        final BitIbaFactory bitIbaFactory = BitIbaFactoryFromLongIbaFactory.create(longIbaFactory, 0, TEN);

        assertThatThrownBy(bitIbaFactory::create).isSameAs(lengthException).hasMessage("length failed");

        assertThatThrownBy(() -> longIba.get(new long[1], 0, ZERO, 1))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");
    }

    @Test
    void failedCreateSuppressesSameIOExceptionTest() {
        final LongIba delegate = LongIbaFromLongArray.create(new long[] {0x0123456789ABCDEFL});
        final IOException exception = new IOException("length and close failed");

        final LongIba longIba = new LongIba() {
            @Override
            public BigInteger length() throws IOException {
                throw exception;
            }

            @Override
            public void get(final long[] array, final int arrayOffset, final BigInteger ibaStart, final int length)
                    throws IOException {
                delegate.get(array, arrayOffset, ibaStart, length);
            }

            @Override
            public void close() throws IOException {
                delegate.close();
                throw exception;
            }
        };

        final LongIbaFactory longIbaFactory = () -> longIba;
        final BitIbaFactory bitIbaFactory = BitIbaFactoryFromLongIbaFactory.create(longIbaFactory, 0, TEN);

        assertThatThrownBy(bitIbaFactory::create)
                .isSameAs(exception)
                .hasMessage("length and close failed")
                .satisfies(actual -> assertThat(actual.getSuppressed()).isEmpty());

        assertThatThrownBy(() -> longIba.get(new long[1], 0, ZERO, 1))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");
    }

    @Test
    void failedCreateSuppressesCloseExceptionTest() {
        final LongIba delegate = LongIbaFromLongArray.create(new long[] {0x0123456789ABCDEFL});
        final IOException closeException = new IOException("close failed");

        final LongIba longIba = new LongIba() {
            @Override
            public BigInteger length() throws IOException {
                return delegate.length();
            }

            @Override
            public void get(final long[] array, final int arrayOffset, final BigInteger ibaStart, final int length)
                    throws IOException {
                delegate.get(array, arrayOffset, ibaStart, length);
            }

            @Override
            public void close() throws IOException {
                delegate.close();
                throw closeException;
            }
        };

        final LongIbaFactory longIbaFactory = () -> longIba;
        final BitIbaFactory bitIbaFactory = BitIbaFactoryFromLongIbaFactory.create(longIbaFactory, -1, TEN);

        assertThatThrownBy(bitIbaFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=-1) < 0 not allowed!")
                .satisfies(exception -> assertThat(exception.getSuppressed()).containsExactly(closeException));
    }

    @Test
    void nullLongIbaTest() {
        final LongIbaFactory longIbaFactory = () -> null;

        final BitIbaFactory bitIbaFactory = BitIbaFactoryFromLongIbaFactory.create(longIbaFactory, 0, TEN);

        assertThatThrownBy(bitIbaFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("longIba (=null) == null not allowed!");
    }

    @Test
    void failedCreateSuppressesRuntimeCloseExceptionTest() {
        final LongIba delegate = LongIbaFromLongArray.create(new long[] {0x0123456789ABCDEFL});
        final RuntimeException closeException = new RuntimeException("close failed");

        final LongIba longIba = new LongIba() {
            @Override
            public BigInteger length() throws IOException {
                return delegate.length();
            }

            @Override
            public void get(final long[] array, final int arrayOffset, final BigInteger ibaStart, final int length)
                    throws IOException {
                delegate.get(array, arrayOffset, ibaStart, length);
            }

            @Override
            public void close() throws IOException {
                delegate.close();
                throw closeException;
            }
        };

        final LongIbaFactory longIbaFactory = () -> longIba;
        final BitIbaFactory bitIbaFactory = BitIbaFactoryFromLongIbaFactory.create(longIbaFactory, -1, TEN);

        assertThatThrownBy(bitIbaFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=-1) < 0 not allowed!")
                .satisfies(exception -> assertThat(exception.getSuppressed()).containsExactly(closeException));
    }
}
