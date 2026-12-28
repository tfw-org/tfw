package tfw.immutable.iis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.math.BigInteger;
import org.junit.jupiter.api.Test;

final class AbstractIisTest {
    @Test
    void legacyReadCheckArgumentsTest() {
        final TestIis iis = new TestIis();

        assertThatThrownBy(() -> iis.legacyReadCheck(null, 0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array (=null) == null not allowed!");

        assertThatThrownBy(() -> iis.legacyReadCheck(new byte[1], -1, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("offset (=-1) < 0 not allowed!");

        assertThatThrownBy(() -> iis.legacyReadCheck(new byte[1], 0, -1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("length (=-1) < 0 not allowed!");
    }

    @Test
    void legacyReadCheckStateTest() throws IOException {
        final TestIis iis = new TestIis();

        assertThat(iis.legacyReadCheck(new byte[1], 0, 0)).isEqualTo(BigInteger.ZERO);

        assertThat(iis.legacyReadCheck(new byte[1], 0, 1)).isNull();

        iis.close();

        assertThat(iis.legacyReadCheck(new byte[1], 0, 0)).isEqualTo(BigInteger.ZERO);

        assertThat(iis.legacyReadCheck(new byte[1], 0, 1)).isEqualTo(BigInteger.valueOf(-1));
    }

    @Test
    void capacityReadCheckArgumentsTest() {
        final TestIis iis = new TestIis();

        assertThatThrownBy(() -> iis.capacityReadCheck(-1, 0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("arrayLength (=-1) < 0 not allowed!");

        assertThatThrownBy(() -> iis.capacityReadCheck(1, -1, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("offset (=-1) < 0 not allowed!");

        assertThatThrownBy(() -> iis.capacityReadCheck(1, 0, -1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("length (=-1) < 0 not allowed!");

        assertThatThrownBy(() -> iis.capacityReadCheck(1, 2, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("offset (=2) > 1 not allowed!");

        assertThatThrownBy(() -> iis.capacityReadCheck(1, 0, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("length (=2) > 1 not allowed!");

        assertThatThrownBy(() -> iis.capacityReadCheck(2, 1, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("length (=2) > 1 not allowed!");
    }

    @Test
    void capacityReadCheckStateTest() throws IOException {
        final TestIis iis = new TestIis();

        assertThat(iis.capacityReadCheck(1, 0, 0)).isEqualTo(BigInteger.ZERO);

        assertThat(iis.capacityReadCheck(1, 0, 1)).isNull();

        iis.close();

        assertThat(iis.capacityReadCheck(1, 0, 0)).isEqualTo(BigInteger.ZERO);

        assertThat(iis.capacityReadCheck(1, 0, 1)).isEqualTo(BigInteger.valueOf(-1));
    }

    @Test
    void skipTest() throws IOException {
        final TestIis iis = new TestIis();

        assertThat(iis.skip(0)).isZero();
        assertThat(iis.skip(-1)).isZero();
        assertThat(iis.getSkipCalls()).isZero();

        assertThat(iis.skip(1)).isEqualTo(1);
        assertThat(iis.getSkipCalls()).isEqualTo(1);
    }

    private static final class TestIis extends AbstractIis {
        private int skipCalls;

        BigInteger legacyReadCheck(final Object array, final int offset, final int length) {
            return readCheck(array, offset, length);
        }

        BigInteger capacityReadCheck(final int arrayLength, final int offset, final int length) {
            return readCheck(arrayLength, offset, length);
        }

        int getSkipCalls() {
            return skipCalls;
        }

        @Override
        protected void closeImpl() {
            // Nothing to close.
        }

        @Override
        protected long skipImpl(final long n) {
            skipCalls++;

            return n;
        }
    }
}
