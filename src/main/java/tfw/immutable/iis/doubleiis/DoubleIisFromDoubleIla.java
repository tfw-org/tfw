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
        private final IisFromIla<DoubleIla, double[]> iisFromIla;

        private DoubleIisImpl(final DoubleIla ila) {
            iisFromIla = new IisFromIla<>(ila, DoubleIla::get);
        }

        @Override
        protected void closeImpl() throws IOException {
            iisFromIla.close();
        }

        @Override
        protected int readImpl(double[] array, int offset, int length) throws IOException {
            return iisFromIla.read(array, array.length, offset, length);
        }

        @Override
        protected long skipImpl(long n) throws IOException {
            return iisFromIla.skip(n);
        }
    }
}
// AUTO GENERATED FROM TEMPLATE
