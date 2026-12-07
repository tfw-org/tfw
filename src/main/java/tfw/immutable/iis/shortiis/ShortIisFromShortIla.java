package tfw.immutable.iis.shortiis;

import java.io.IOException;
import tfw.immutable.iis.functions.IisFromIla;
import tfw.immutable.ila.shortila.ShortIla;

public final class ShortIisFromShortIla {
    private ShortIisFromShortIla() {}

    public static ShortIis create(final ShortIla ila) {
        return new ShortIisImpl(ila);
    }

    private static class ShortIisImpl extends AbstractShortIis {
        private final IisFromIla<short[]> iisFromIla;

        public ShortIisImpl(final ShortIla ila) {
            iisFromIla = new IisFromIla<>(
                    ila, (array, offset, ilaStart, length) -> ila.get(array, offset, ilaStart, length));
        }

        @Override
        protected void closeImpl() throws IOException {
            iisFromIla.close();
        }

        @Override
        protected int readImpl(short[] array, int offset, int length) throws IOException {
            return iisFromIla.read(array, offset, length);
        }

        @Override
        protected long skipImpl(long n) throws IOException {
            return iisFromIla.skip(n);
        }
    }
}
// AUTO GENERATED FROM TEMPLATE
