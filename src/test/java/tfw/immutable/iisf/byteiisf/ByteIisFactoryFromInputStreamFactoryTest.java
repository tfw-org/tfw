package tfw.immutable.iisf.byteiisf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import tfw.immutable.iis.byteiis.ByteIis;
import tfw.immutable.iis.byteiis.InputStreamFactory;

final class ByteIisFactoryFromInputStreamFactoryTest {
    @Test
    void argumentsTest() {
        assertThatThrownBy(() -> ByteIisFactoryFromInputStreamFactory.create(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("inputStreamFactory (=null) == null not allowed!");
    }

    @Test
    void createTest() throws IOException {
        final byte[] expectedArray = {9, 8, 7, 6, 5, 4, 3, 2, 1, 0};
        final TestInputStreamFactory tisf = new TestInputStreamFactory(expectedArray);
        final ByteIisFactory bif = ByteIisFactoryFromInputStreamFactory.create(tisf);

        try (ByteIis first = bif.create();
                ByteIis second = bif.create()) {
            final byte[] firstByte = new byte[1];
            final byte[] secondArray = new byte[expectedArray.length];
            final byte[] remainingArray = new byte[expectedArray.length - 1];

            assertThat(first.read(firstByte, 0, firstByte.length)).isEqualTo(1);
            assertThat(firstByte[0]).isEqualTo(expectedArray[0]);

            assertThat(second.read(secondArray, 0, secondArray.length)).isEqualTo(expectedArray.length);
            assertThat(secondArray).isEqualTo(expectedArray);

            assertThat(first.read(remainingArray, 0, remainingArray.length)).isEqualTo(remainingArray.length);
            assertThat(remainingArray).isEqualTo(Arrays.copyOfRange(expectedArray, 1, expectedArray.length));
        }

        assertThat(tisf.streams).hasSize(2);
        assertThat(tisf.streams.get(0).closeCalled).isTrue();
        assertThat(tisf.streams.get(1).closeCalled).isTrue();
    }

    @Test
    void inputStreamFactoryExceptionTest() {
        final ByteIisFactory bif = ByteIisFactoryFromInputStreamFactory.create(() -> {
            throw new IOException("Input stream creation failed!");
        });

        assertThatThrownBy(bif::create).isInstanceOf(IOException.class).hasMessage("Input stream creation failed!");
    }

    @Test
    void nullInputStreamTest() {
        final ByteIisFactory bif = ByteIisFactoryFromInputStreamFactory.create(() -> null);

        assertThatThrownBy(bif::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("inputStream == null not allowed!");
    }

    private static class TestInputStreamFactory implements InputStreamFactory {
        private final byte[] array;

        private final List<TestInputStream> streams = new ArrayList<>();

        TestInputStreamFactory(final byte[] array) {
            this.array = array;
        }

        @Override
        public InputStream create() {
            final TestInputStream tis = new TestInputStream(array);

            streams.add(tis);

            return tis;
        }
    }

    private static class TestInputStream extends ByteArrayInputStream {
        private boolean closeCalled = false;

        TestInputStream(final byte[] array) {
            super(array);
        }

        @Override
        public void close() throws IOException {
            closeCalled = true;
            super.close();
        }
    }
}
