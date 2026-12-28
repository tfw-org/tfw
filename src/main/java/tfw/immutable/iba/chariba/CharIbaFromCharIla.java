package tfw.immutable.iba.chariba;

import java.io.IOException;
import java.math.BigInteger;
import tfw.check.Arguments;
import tfw.immutable.ila.charila.CharIla;

public final class CharIbaFromCharIla {
    private CharIbaFromCharIla() {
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
    public static CharIba create(CharIla ila) {
        Arguments.checkNotNull(ila, "ila");

        return new CharIbaImpl(ila);
    }

    private static class CharIbaImpl extends AbstractCharIba {
        private final CharIla ila;

        private CharIbaImpl(CharIla ila) {
            this.ila = ila;
        }

        @Override
        protected BigInteger lengthImpl() throws IOException {
            return BigInteger.valueOf(ila.length());
        }

        @Override
        protected void getImpl(char[] array, int arrayOffset, BigInteger ibaStart, int length) throws IOException {
            ila.get(array, arrayOffset, ibaStart.longValueExact(), length);
        }

        @Override
        protected void closeImpl() throws IOException {
            ila.close();
        }
    }
}
// AUTO GENERATED FROM TEMPLATE
