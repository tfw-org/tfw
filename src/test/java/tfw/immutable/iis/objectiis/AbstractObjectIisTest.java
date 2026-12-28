package tfw.immutable.iis.objectiis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import org.junit.jupiter.api.Test;

final class AbstractObjectIisTest {
    @Test
    void argumentsTest() throws IOException {
        try (TestObjectIis ti = new TestObjectIis()) {
            final Object[] array = new Object[11];

            assertThatThrownBy(() -> ti.read(null, 0, 1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("array (=null) == null not allowed!");
            assertThatThrownBy(() -> ti.read(array, -1, 1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("offset (=-1) < 0 not allowed!");
            assertThatThrownBy(() -> ti.read(array, 0, -1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("length (=-1) < 0 not allowed!");
            assertThat(ti.read(array, 0, 0)).isZero();
            assertThat(ti.isReadCalled()).isFalse();
            assertThat(ti.read(array, 0, 1)).isEqualTo(1);
            assertThat(ti.isReadCalled()).isTrue();
            assertThat(ti.skip(0)).isZero();
            assertThat(ti.skip(1)).isEqualTo(1);
        }
    }

    @Test
    void closedTest() throws IOException {
        final TestObjectIis ti = new TestObjectIis();
        final Object[] array = new Object[11];

        ti.close();

        assertThat(ti.isCloseCalled()).isTrue();
        assertThat(ti.read(array, 0, array.length)).isEqualTo(-1);
        assertThat(ti.skip(10)).isZero();

        ti.setCloseCalled(false);
        ti.close();

        assertThat(ti.isCloseCalled()).isFalse();
    }

    private static class TestObjectIis extends AbstractObjectIis<Object> {
        private boolean closeCalled = false;
        private boolean readCalled = false;

        private void setCloseCalled(final boolean closeCalled) {
            this.closeCalled = closeCalled;
        }

        private boolean isCloseCalled() {
            return closeCalled;
        }

        private boolean isReadCalled() {
            return readCalled;
        }

        @Override
        protected void closeImpl() throws IOException {
            closeCalled = true;
        }

        @Override
        protected int readImpl(Object[] array, int offset, int length) throws IOException {
            readCalled = true;
            return length;
        }

        @Override
        protected long skipImpl(long n) throws IOException {
            return n;
        }
    }
}
// AUTO GENERATED FROM TEMPLATE
