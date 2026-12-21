package tfw.immutable.iis.booleaniis;

import java.io.IOException;
import tfw.immutable.iis.functions.IisFromIla;
import tfw.immutable.ila.booleanila.BooleanIla;

public final class BooleanIisFromBooleanIla {
    private BooleanIisFromBooleanIla() {}

    public static BooleanIis create(final BooleanIla ila) {
        return new BooleanIisImpl(ila);
    }

    private static class BooleanIisImpl extends AbstractBooleanIis {
        private final IisFromIla<BooleanIla, boolean[]> iisFromIla;

        private BooleanIisImpl(final BooleanIla ila) {
            iisFromIla = new IisFromIla<>(ila, BooleanIla::get);
        }

        @Override
        protected void closeImpl() throws IOException {
            iisFromIla.close();
        }

        @Override
        protected int readImpl(boolean[] array, int offset, int length) throws IOException {
            return iisFromIla.read(array, array.length, offset, length);
        }

        @Override
        protected long skipImpl(long n) throws IOException {
            return iisFromIla.skip(n);
        }
    }
}
// AUTO GENERATED FROM TEMPLATE
