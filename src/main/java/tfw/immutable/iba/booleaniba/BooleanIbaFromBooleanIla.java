package tfw.immutable.iba.booleaniba;

import java.io.IOException;
import java.math.BigInteger;
import tfw.check.Arguments;
import tfw.immutable.ila.booleanila.BooleanIla;

public final class BooleanIbaFromBooleanIla {
    private BooleanIbaFromBooleanIla() {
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
    public static BooleanIba create(BooleanIla ila) {
        Arguments.checkNotNull(ila, "ila");

        return new BooleanIbaImpl(ila);
    }

    private static class BooleanIbaImpl extends AbstractBooleanIba {
        private final BooleanIla ila;

        private BooleanIbaImpl(BooleanIla ila) {
            this.ila = ila;
        }

        @Override
        protected BigInteger lengthImpl() throws IOException {
            return BigInteger.valueOf(ila.length());
        }

        @Override
        protected void getImpl(boolean[] array, int arrayOffset, BigInteger ibaStart, int length) throws IOException {
            ila.get(array, arrayOffset, ibaStart.longValueExact(), length);
        }

        @Override
        protected void closeImpl() throws IOException {
            ila.close();
        }
    }
}
// AUTO GENERATED FROM TEMPLATE
