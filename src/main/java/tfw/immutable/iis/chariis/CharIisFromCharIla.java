package tfw.immutable.iis.chariis;

import java.io.IOException;
import tfw.immutable.iis.functions.IisFromIla;
import tfw.immutable.ila.charila.CharIla;

public final class CharIisFromCharIla {
    private CharIisFromCharIla() {}

    public static CharIis create(final CharIla ila) {
        return new CharIisImpl(ila);
    }

    private static class CharIisImpl extends AbstractCharIis {
        private final IisFromIla<CharIla, char[]> iisFromIla;

        private CharIisImpl(final CharIla ila) {
            iisFromIla = new IisFromIla<>(ila, CharIla::get);
        }

        @Override
        protected void closeImpl() throws IOException {
            iisFromIla.close();
        }

        @Override
        protected int readImpl(char[] array, int offset, int length) throws IOException {
            return iisFromIla.read(array, array.length, offset, length);
        }

        @Override
        protected long skipImpl(long n) throws IOException {
            return iisFromIla.skip(n);
        }
    }
}
// AUTO GENERATED FROM TEMPLATE
