package tfw.immutable.iis.objectiis;

import java.io.IOException;
import tfw.immutable.iis.functions.IisFromIla;
import tfw.immutable.ila.objectila.ObjectIla;

public final class ObjectIisFromObjectIla {
    private ObjectIisFromObjectIla() {}

    public static <T> ObjectIis<T> create(final ObjectIla<T> ila) {
        return new ObjectIisImpl<>(ila);
    }

    private static class ObjectIisImpl<T> extends AbstractObjectIis<T> {
        private final IisFromIla<T[]> iisFromIla;

        public ObjectIisImpl(final ObjectIla<T> ila) {
            iisFromIla = new IisFromIla<>(
                    ila, (array, offset, ilaStart, length) -> ila.get(array, offset, ilaStart, length));
        }

        @Override
        protected void closeImpl() throws IOException {
            iisFromIla.close();
        }

        @Override
        protected int readImpl(T[] array, int offset, int length) throws IOException {
            return iisFromIla.read(array, offset, length);
        }

        @Override
        protected long skipImpl(long n) throws IOException {
            return iisFromIla.skip(n);
        }
    }
}
// AUTO GENERATED FROM TEMPLATE
