package tfw.immutable.iis.byteiis;

import java.io.IOException;
import tfw.immutable.iis.functions.IisFromIla;
import tfw.immutable.ila.byteila.ByteIla;

public final class ByteIisFromByteIla {
    private ByteIisFromByteIla() {}

    public static ByteIis create(final ByteIla ila) {
        return new ByteIisImpl(ila);
    }

    private static class ByteIisImpl extends AbstractByteIis {
        private final IisFromIla<byte[]> iisFromIla;

        public ByteIisImpl(final ByteIla ila) {
            iisFromIla = new IisFromIla<>(
                    ila, (array, offset, ilaStart, length) -> ila.get(array, offset, ilaStart, length));
        }

        @Override
        protected void closeImpl() throws IOException {
            iisFromIla.close();
        }

        @Override
        protected int readImpl(byte[] array, int offset, int length) throws IOException {
            return iisFromIla.read(array, offset, length);
        }

        @Override
        protected long skipImpl(long n) throws IOException {
            return iisFromIla.skip(n);
        }
    }
}
// AUTO GENERATED FROM TEMPLATE
