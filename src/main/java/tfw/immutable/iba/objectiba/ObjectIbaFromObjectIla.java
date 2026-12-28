package tfw.immutable.iba.objectiba;

import java.io.IOException;
import java.math.BigInteger;
import tfw.check.Arguments;
import tfw.immutable.ila.objectila.ObjectIla;

public final class ObjectIbaFromObjectIla {
    private ObjectIbaFromObjectIla() {
        // non-instantiable class
    }

    /**
     * Creates an immutable array backed by the supplied ILA.
     *
     * <p>The supplied ILA is not copied. Ownership of the ILA is transferred
     * to the returned IBA, which closes the ILA when the IBA is closed.
     *
     * @param ila the ILA whose ownership is transferred to the returned IBA
     * @return an IBA backed by the supplied ILA
     */
    public static <T> ObjectIba<T> create(ObjectIla<T> ila) {
        Arguments.checkNotNull(ila, "ila");

        return new ObjectIbaImpl<>(ila);
    }

    private static class ObjectIbaImpl<T> extends AbstractObjectIba<T> {
        private final ObjectIla<T> ila;

        private ObjectIbaImpl(ObjectIla<T> ila) {
            this.ila = ila;
        }

        @Override
        protected BigInteger lengthImpl() throws IOException {
            return BigInteger.valueOf(ila.length());
        }

        @Override
        protected void getImpl(T[] array, int arrayOffset, BigInteger ibaStart, int length) throws IOException {
            ila.get(array, arrayOffset, ibaStart.longValueExact(), length);
        }

        @Override
        protected void closeImpl() throws IOException {
            ila.close();
        }
    }
}
// AUTO GENERATED FROM TEMPLATE
