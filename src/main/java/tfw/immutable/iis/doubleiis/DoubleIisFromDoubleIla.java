package tfw.immutable.iis.doubleiis;

import java.io.IOException;
import tfw.immutable.iis.functions.IisFromIla;
import tfw.immutable.ila.doubleila.DoubleIla;

public final class DoubleIisFromDoubleIla {
    private DoubleIisFromDoubleIla() {}

    public static DoubleIis create(final DoubleIla ila) {
        return new DoubleIisImpl(ila);
    }

    private static class DoubleIisImpl extends AbstractDoubleIis {
        private final IisFromIla<double[]> iisFromIla;

        public DoubleIisImpl(final DoubleIla ila) {
            iisFromIla = new IisFromIla<>(
                    ila, (array, offset, ilaStart, length) -> ila.get(array, offset, ilaStart, length));
        }

        @Override
        protected void closeImpl() throws IOException {
            iisFromIla.close();
        }

        @Override
        protected int readImpl(double[] array, int offset, int length) throws IOException {
            return iisFromIla.read(array, offset, length);
        }

        @Override
        protected long skipImpl(long n) throws IOException {
            return iisFromIla.skip(n);
        }
    }
}
// AUTO GENERATED FROM TEMPLATE
