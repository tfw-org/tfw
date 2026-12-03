package tfw.immutable.ilaf.bitilaf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import org.junit.jupiter.api.Test;
import tfw.immutable.ila.longila.LongIla;
import tfw.immutable.ila.longila.LongIlaFromArray;
import tfw.immutable.ilaf.longilaf.LongIlaFactory;
import tfw.immutable.ilaf.longilaf.LongIlaFactoryFromBitIlaFactory;

final class BitIlaFactoryFromLongIlaFactoryTest {
    @Test
    void argumentTest() {
        assertThatThrownBy(() -> BitIlaFactoryFromLongIlaFactory.create(null, 0, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("longIlaFactory == null not allowed!");
    }

    @Test
    void createTest() {
        final BitIlaFactory bitIlaFactory = BitIlaFactoryFill.create(false, 10);
        final LongIlaFactory longIlaFactory = LongIlaFactoryFromBitIlaFactory.create(bitIlaFactory);

        assertThat(BitIlaFactoryFromLongIlaFactory.create(longIlaFactory, 0, 10).create())
                .isNotNull();
    }

    @Test
    void closesLongIlaWhenBitIlaCreationFailsTest() {
        final LongIla longIla = LongIlaFromArray.create(new long[0]);
        final LongIlaFactory longIlaFactory = () -> longIla;
        final BitIlaFactory bitIlaFactory = BitIlaFactoryFromLongIlaFactory.create(longIlaFactory, 0, 1);

        assertThatThrownBy(bitIlaFactory::create).isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(longIla::length)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");
    }

    @Test
    void suppressesCloseExceptionWhenBitIlaCreationFailsTest() {
        final IOException closeException = new IOException("Could not close longIla!");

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

        final LongIlaFactory longIlaFactory = () -> longIla;
        final BitIlaFactory bitIlaFactory = BitIlaFactoryFromLongIlaFactory.create(longIlaFactory, 0, 1);

        assertThatThrownBy(bitIlaFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .satisfies(exception -> assertThat(exception.getSuppressed()).containsExactly(closeException));
    }

    @Test
    void nullLongIlaTest() {
        final LongIlaFactory longIlaFactory = () -> null;
        final BitIlaFactory bitIlaFactory = BitIlaFactoryFromLongIlaFactory.create(longIlaFactory, 0, 1);

        assertThatThrownBy(bitIlaFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("longIla == null not allowed!");
    }
}
