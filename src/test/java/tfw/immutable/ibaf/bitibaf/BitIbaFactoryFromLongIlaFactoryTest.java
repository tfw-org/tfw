package tfw.immutable.ibaf.bitibaf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.iba.bitiba.BitIba;
import tfw.immutable.ila.longila.LongIla;
import tfw.immutable.ilaf.longilaf.LongIlaFactory;
import tfw.immutable.ilaf.longilaf.LongIlaFactoryFromArray;

final class BitIbaFactoryFromLongIlaFactoryTest {
    private static final BigInteger TEN = BigInteger.TEN;
    private static final BigInteger SIXTY_FIVE = BigInteger.valueOf(65);

    @Test
    void argumentTest() {
        assertThatThrownBy(() -> BitIbaFactoryFromLongIlaFactory.create(null, 0, TEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("longIlaFactory (=null) == null not allowed!");
    }

    @Test
    void parameterTest() {
        final LongIlaFactory longIlaFactory = LongIlaFactoryFromArray.create(new long[2]);

        final BitIbaFactory negativeOffsetFactory = BitIbaFactoryFromLongIlaFactory.create(longIlaFactory, -1, TEN);
        assertThatThrownBy(negativeOffsetFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=-1) < 0 not allowed!");

        final BitIbaFactory excessiveOffsetFactory = BitIbaFactoryFromLongIlaFactory.create(longIlaFactory, 64, TEN);
        assertThatThrownBy(excessiveOffsetFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=64) > 63 not allowed!");

        final BitIbaFactory nullLengthFactory = BitIbaFactoryFromLongIlaFactory.create(longIlaFactory, 0, null);
        assertThatThrownBy(nullLengthFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=null) == null not allowed!");

        final BitIbaFactory negativeLengthFactory =
                BitIbaFactoryFromLongIlaFactory.create(longIlaFactory, 0, BigInteger.valueOf(-1));
        assertThatThrownBy(negativeLengthFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=-1) < 0 not allowed!");
    }

    @Test
    void createTest() throws Exception {
        final long[] source = {0x0123456789ABCDEFL, 0xFEDCBA9876543210L};
        final long[] actual = new long[1];

        final BitIbaFactory factory =
                BitIbaFactoryFromLongIlaFactory.create(LongIlaFactoryFromArray.create(source), 0, SIXTY_FIVE);

        try (BitIba first = factory.create();
                BitIba second = factory.create()) {
            assertThat(first).isNotSameAs(second);
            assertThat(first.lengthInBits()).isEqualTo(SIXTY_FIVE);
            assertThat(second.lengthInBits()).isEqualTo(SIXTY_FIVE);

            first.get(actual, 0, BigInteger.valueOf(63), 2);
            assertThat(actual).containsExactly(0xC000000000000000L);

            second.get(actual, 0, BigInteger.valueOf(63), 2);
            assertThat(actual).containsExactly(0xC000000000000000L);
        }
    }

    @Test
    void closeTest() throws Exception {
        final LongIla[] createdLongIla = new LongIla[1];

        final LongIlaFactory longIlaFactory = () -> {
            createdLongIla[0] = tfw.immutable.ila.longila.LongIlaFromArray.create(new long[] {0x0123456789ABCDEFL});
            return createdLongIla[0];
        };

        final BitIba bitIba =
                BitIbaFactoryFromLongIlaFactory.create(longIlaFactory, 0, TEN).create();

        bitIba.close();

        assertThatThrownBy(createdLongIla[0]::length)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");
    }

    @Test
    void failedCreateClosesLongIlaTest() {
        final LongIla[] createdLongIla = new LongIla[1];

        final LongIlaFactory longIlaFactory = () -> {
            createdLongIla[0] = tfw.immutable.ila.longila.LongIlaFromArray.create(new long[] {0x0123456789ABCDEFL});
            return createdLongIla[0];
        };

        final BitIbaFactory factory = BitIbaFactoryFromLongIlaFactory.create(longIlaFactory, -1, TEN);

        assertThatThrownBy(factory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=-1) < 0 not allowed!");

        assertThatThrownBy(createdLongIla[0]::length)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");
    }

    @Test
    void nullLongIlaTest() {
        final LongIlaFactory longIlaFactory = () -> null;

        final BitIbaFactory factory = BitIbaFactoryFromLongIlaFactory.create(longIlaFactory, 0, TEN);

        assertThatThrownBy(factory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ila (=null) == null not allowed!");
    }

    @Test
    void failedCreatePreservesIOExceptionTest() {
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

        final BitIbaFactory factory = BitIbaFactoryFromLongIlaFactory.create(() -> longIla, 0, BigInteger.ONE);

        assertThatThrownBy(factory::create).isSameAs(expected).hasMessage("length failed");
    }
}
