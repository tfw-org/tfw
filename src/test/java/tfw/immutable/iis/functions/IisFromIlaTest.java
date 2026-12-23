package tfw.immutable.iis.functions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import org.junit.jupiter.api.Test;
import tfw.immutable.ila.booleanila.AbstractBooleanIla;
import tfw.immutable.ila.booleanila.BooleanIla;
import tfw.immutable.ila.booleanila.BooleanIlaFromArray;

final class IisFromIlaTest {
    @Test
    void argumentsTest() throws IOException {
        final BooleanIla ila = BooleanIlaFromArray.create(new boolean[2]);

        assertThatThrownBy(() -> new IisFromIla<>(null, BooleanIla::get))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ila == null not allowed!");

        assertThatThrownBy(() -> new IisFromIla<BooleanIla, boolean[]>(ila, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ilaReader == null not allowed!");

        final IisFromIla<BooleanIla, boolean[]> iis = new IisFromIla<>(ila, BooleanIla::get);

        assertThatThrownBy(() -> iis.read(null, 0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array (=null) == null not allowed!");

        assertThatThrownBy(() -> iis.read(new boolean[1], -1, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("offset (=-1) < 0 not allowed!");

        assertThatThrownBy(() -> iis.read(new boolean[1], 0, -1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("length (=-1) < 0 not allowed!");

        assertThatThrownBy(() -> iis.read(new boolean[1], 0, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("offset+length (=2) > array.length (=1) not allowed!");

        iis.close();
    }

    @Test
    void readTest() throws IOException {
        final boolean[] expected = {true, false, true, false};
        final BooleanIla ila = BooleanIlaFromArray.create(expected);
        final IisFromIla<BooleanIla, boolean[]> iis = new IisFromIla<>(ila, BooleanIla::get);

        final boolean[] actual = new boolean[expected.length];

        assertThat(iis.read(actual, 0, 0)).isZero();
        assertThat(iis.read(actual, 0, 2)).isEqualTo(2);
        assertThat(iis.read(actual, 2, 2)).isEqualTo(2);
        assertThat(iis.read(actual, 0, 1)).isEqualTo(-1);
        assertThat(actual).isEqualTo(expected);

        iis.close();
    }

    @Test
    void readExceptionTest() throws IOException {
        final boolean[] expected = {true, false};
        final BooleanIla ila = BooleanIlaFromArray.create(expected);
        final boolean[] fail = {true};

        final IisFromIla<BooleanIla, boolean[]> iis = new IisFromIla<>(ila, (source, array, offset, start, length) -> {
            if (fail[0]) {
                fail[0] = false;
                throw new IOException("Read failed");
            }

            source.get(array, offset, start, length);
        });

        final boolean[] actual = new boolean[expected.length];

        assertThatThrownBy(() -> iis.read(actual, 0, actual.length))
                .isInstanceOf(IOException.class)
                .hasMessage("Read failed");

        assertThat(iis.read(actual, 0, actual.length)).isEqualTo(expected.length);
        assertThat(actual).isEqualTo(expected);

        iis.close();
    }

    @Test
    void skipTest() throws IOException {
        final BooleanIla ila = BooleanIlaFromArray.create(new boolean[4]);
        final IisFromIla<BooleanIla, boolean[]> iis = new IisFromIla<>(ila, BooleanIla::get);

        assertThat(iis.skip(0)).isZero();
        assertThat(iis.skip(-1)).isZero();
        assertThat(iis.skip(2)).isEqualTo(2);
        assertThat(iis.skip(Long.MAX_VALUE)).isEqualTo(2);
        assertThat(iis.skip(1)).isZero();

        iis.close();
    }

    @Test
    void closeTest() throws IOException {
        final BooleanIla ila = BooleanIlaFromArray.create(new boolean[2]);
        final IisFromIla<BooleanIla, boolean[]> iis = new IisFromIla<>(ila, BooleanIla::get);

        iis.close();
        iis.close();

        assertThatThrownBy(ila::length)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");

        assertThat(iis.read(new boolean[1], 0, 1)).isEqualTo(-1);
        assertThat(iis.read(new boolean[1], 0, 0)).isZero();
        assertThat(iis.skip(1)).isZero();
        assertThat(iis.skip(0)).isZero();
    }

    @Test
    void closeFailureTest() throws IOException {
        final FailingCloseBooleanIla ila = new FailingCloseBooleanIla();
        final IisFromIla<BooleanIla, boolean[]> iis = new IisFromIla<>(ila, BooleanIla::get);

        assertThatThrownBy(iis::close).isInstanceOf(IOException.class).hasMessage("Close failed");

        ila.setFailClose(false);
        iis.close();

        assertThat(ila.getCloseCalls()).isEqualTo(1);
        assertThat(iis.read(new boolean[1], 0, 1)).isEqualTo(-1);
    }

    @Test
    void zeroSkipDoesNotQueryLengthTest() throws IOException {
        final BooleanIla ila = new FailingLengthBooleanIla();
        final IisFromIla<BooleanIla, boolean[]> iis = new IisFromIla<>(ila, BooleanIla::get);

        assertThat(iis.skip(0)).isZero();
        assertThat(iis.skip(-1)).isZero();

        iis.close();
    }

    private static final class FailingCloseBooleanIla extends AbstractBooleanIla {
        private boolean failClose = true;
        private int closeCalls = 0;

        void setFailClose(final boolean failClose) {
            this.failClose = failClose;
        }

        int getCloseCalls() {
            return closeCalls;
        }

        @Override
        protected void closeImpl() throws IOException {
            closeCalls++;

            if (failClose) {
                throw new IOException("Close failed");
            }
        }

        @Override
        protected long lengthImpl() {
            return 0;
        }

        @Override
        protected void getImpl(final boolean[] array, final int offset, final long start, final int length) {
            // No elements are needed by this test.
        }
    }

    private static final class FailingLengthBooleanIla extends AbstractBooleanIla {
        @Override
        protected void closeImpl() {
            // Nothing to close.
        }

        @Override
        protected long lengthImpl() throws IOException {
            throw new IOException("Length should not be queried");
        }

        @Override
        protected void getImpl(final boolean[] array, final int offset, final long start, final int length) {
            // No elements are needed by this test.
        }
    }
}
