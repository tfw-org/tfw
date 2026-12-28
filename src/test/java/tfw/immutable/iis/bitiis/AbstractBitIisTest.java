package tfw.immutable.iis.bitiis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import org.junit.jupiter.api.Test;
import tfw.immutable.Bit;

final class AbstractBitIisTest {
    @Test
    void argumentsTest() throws IOException {
        try (TestBitIis ti = new TestBitIis()) {
            final long[] array = new long[11];

            assertThatThrownBy(() -> ti.read(null, 0, 1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("array (=null) == null not allowed!");

            assertThatThrownBy(() -> ti.read(array, -1, 1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("arrayOffsetInBits (=-1) < 0 not allowed!");

            assertThatThrownBy(() -> ti.read(array, 0, -1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("lengthInBits (=-1) < 0 not allowed!");

            assertThatThrownBy(() -> ti.read(array, BitIis.MAX_BITS_IN_ARRAY + 1, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("arrayOffsetInBits (=" + (Bit.MAX_BITS_IN_ARRAY + 1) + ") > MAX_BITS_IN_ARRAY (="
                            + Bit.MAX_BITS_IN_ARRAY + ") not allowed!");

            assertThatThrownBy(() -> ti.read(array, 0, BitIis.MAX_BITS_IN_ARRAY + 1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("lengthInBits (=" + (Bit.MAX_BITS_IN_ARRAY + 1) + ") > MAX_BITS_IN_ARRAY (="
                            + Bit.MAX_BITS_IN_ARRAY + ") not allowed!");

            assertThatThrownBy(() -> ti.read(array, array.length * (long) Long.SIZE + 1, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("arrayOffsetInBits (=705) > 704 not allowed!");

            assertThatThrownBy(() -> ti.read(array, array.length * (long) Long.SIZE - 1, 2))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("lengthInBits (=2) > 1 not allowed!");

            assertThat(ti.read(array, 0, 0)).isZero();
            assertThat(ti.read(array, 0, 1)).isEqualTo(1);
            assertThat(ti.skip(0)).isZero();
            assertThat(ti.skip(1)).isEqualTo(1);
            assertThatThrownBy(() -> ti.read(array, Long.SIZE, Long.SIZE * 10L + 1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("lengthInBits (=641) > 640 not allowed!");
        }
    }

    @Test
    void closedTest() throws IOException {
        final TestBitIis ti = new TestBitIis();
        final long[] array = new long[11];

        ti.close();

        assertThat(ti.isCloseCalled()).isTrue();
        assertThat(ti.read(array, 0, array.length)).isEqualTo(-1);
        assertThat(ti.skip(10)).isZero();

        ti.setCloseCalled(false);
        ti.close();

        assertThat(ti.isCloseCalled()).isFalse();
    }

    @Test
    void closeFailureTest() throws IOException {
        final TestBitIis ti = new TestBitIis();

        ti.setFailClose(true);

        assertThatThrownBy(ti::close).isInstanceOf(IOException.class).hasMessage("Close failed");

        ti.setFailClose(false);
        ti.close();

        assertThat(ti.closeCalls).isEqualTo(1);
        assertThat(ti.read(new long[1], 0, 1)).isEqualTo(-1);
    }

    @Test
    void skipTest() throws IOException {
        final TestBitIis ti = new TestBitIis();

        assertThat(ti.skip(0)).isZero();
        assertThat(ti.skip(-1)).isZero();
        assertThat(ti.getSkipCalls()).isZero();

        assertThat(ti.skip(1)).isEqualTo(1);
        assertThat(ti.getSkipCalls()).isEqualTo(1);
    }

    private static class TestBitIis extends AbstractBitIis {
        private boolean closeCalled = false;
        private boolean failClose = false;
        private int closeCalls = 0;
        private int skipCalls;

        private void setCloseCalled(final boolean closeCalled) {
            this.closeCalled = closeCalled;
        }

        private boolean isCloseCalled() {
            return closeCalled;
        }

        private void setFailClose(final boolean failClose) {
            this.failClose = failClose;
        }

        private int getSkipCalls() {
            return skipCalls;
        }

        @Override
        protected void closeImpl() throws IOException {
            closeCalled = true;
            closeCalls++;

            if (failClose) {
                throw new IOException("Close failed");
            }
        }

        @Override
        protected long readImpl(long[] array, long arrayOffsetInBits, long lengthInBits) throws IOException {
            return lengthInBits;
        }

        @Override
        protected long skipImpl(final long n) throws IOException {
            skipCalls++;

            return n;
        }
    }

    @Test
    void validateArrayLengthTest() {
        final int maxArrayLength = (int) (Bit.MAX_BITS_IN_ARRAY / Long.SIZE);

        assertThat(AbstractBitIis.validateArrayLength(maxArrayLength)).isEqualTo(maxArrayLength);

        assertThatThrownBy(() -> AbstractBitIis.validateArrayLength(maxArrayLength + 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array.length (=" + (maxArrayLength + 1) + ") > " + maxArrayLength + " not allowed!");
    }
}
