package tfw.immutable.iisf.byteiisf;

import java.io.IOException;
import tfw.check.Arguments;
import tfw.immutable.iis.byteiis.ByteIis;
import tfw.immutable.iis.byteiis.ByteIisFromInputStream;
import tfw.immutable.iis.byteiis.InputStreamFactory;

public final class ByteIisFactoryFromInputStreamFactory {
    private ByteIisFactoryFromInputStreamFactory() {}

    public static ByteIisFactory create(final InputStreamFactory inputStreamFactory) {
        return new ByteIisFactoryImpl(inputStreamFactory);
    }

    private static class ByteIisFactoryImpl implements ByteIisFactory {
        private final InputStreamFactory inputStreamFactory;

        private ByteIisFactoryImpl(final InputStreamFactory inputStreamFactory) {
            Arguments.checkNotNull(inputStreamFactory, "inputStreamFactory");

            this.inputStreamFactory = inputStreamFactory;
        }

        @Override
        public ByteIis create() throws IOException {
            return ByteIisFromInputStream.create(inputStreamFactory.create());
        }
    }
}
