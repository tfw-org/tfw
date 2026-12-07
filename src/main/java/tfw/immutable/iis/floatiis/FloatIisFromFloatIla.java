package tfw.immutable.iis.floatiis;

import java.io.IOException;
import tfw.immutable.iis.functions.IisFromIla;
import tfw.immutable.ila.floatila.FloatIla;

public final class FloatIisFromFloatIla {
    private FloatIisFromFloatIla() {}

    public static FloatIis create(final FloatIla ila) {
        return new FloatIisImpl(ila);
    }

    private static class FloatIisImpl extends AbstractFloatIis {
        private final IisFromIla<float[]> iisFromIla;

        public FloatIisImpl(final FloatIla ila) {
            iisFromIla = new IisFromIla<>(
                    ila, (array, offset, ilaStart, length) -> ila.get(array, offset, ilaStart, length));
        }

        @Override
        protected void closeImpl() throws IOException {
            iisFromIla.close();
        }

        @Override
        protected int readImpl(float[] array, int offset, int length) throws IOException {
            return iisFromIla.read(array, offset, length);
        }

        @Override
        protected long skipImpl(long n) throws IOException {
            return iisFromIla.skip(n);
        }
    }
}
// AUTO GENERATED FROM TEMPLATE
