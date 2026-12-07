package tfw.immutable.iis.longiis;

import java.io.IOException;
import tfw.immutable.iis.functions.IisFromIla;
import tfw.immutable.ila.longila.LongIla;

public final class LongIisFromLongIla {
    private LongIisFromLongIla() {}

    public static LongIis create(final LongIla ila) {
        return new LongIisImpl(ila);
    }

    private static class LongIisImpl extends AbstractLongIis {
        private final IisFromIla<long[]> iisFromIla;

        public LongIisImpl(final LongIla ila) {
            iisFromIla = new IisFromIla<>(
                    ila, (array, offset, ilaStart, length) -> ila.get(array, offset, ilaStart, length));
        }

        @Override
        protected void closeImpl() throws IOException {
            iisFromIla.close();
        }

        @Override
        protected int readImpl(long[] array, int offset, int length) throws IOException {
            return iisFromIla.read(array, offset, length);
        }

        @Override
        protected long skipImpl(long n) throws IOException {
            return iisFromIla.skip(n);
        }
    }
}
// AUTO GENERATED FROM TEMPLATE
