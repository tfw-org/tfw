// booleaniba,byteiba,chariba,doubleiba,floatiba,intiba,longiba,objectiba,shortiba
package ${PACKAGE};

import java.io.IOException;
import java.math.BigInteger;
import tfw.check.Arguments;
import tfw.immutable.ila.${LOWER_NAME}ila.${NAME}Ila;

public final class ${NAME}IbaFrom${NAME}Ila {
    private ${NAME}IbaFrom${NAME}Ila() {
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
    public static ${TEMPLATE_SPACE}${NAME}Iba${TEMPLATE} create(${NAME}Ila${TEMPLATE} ila) {
        Arguments.checkNotNull(ila, "ila");

        return new ${NAME}IbaImpl${DIAMOND}(ila);
    }

    private static class ${NAME}IbaImpl${TEMPLATE} extends Abstract${NAME}Iba${TEMPLATE} {
        private final ${NAME}Ila${TEMPLATE} ila;

        private ${NAME}IbaImpl(${NAME}Ila${TEMPLATE} ila) {
            this.ila = ila;
        }

        @Override
        protected BigInteger lengthImpl() throws IOException {
            return BigInteger.valueOf(ila.length());
        }

        @Override
        protected void getImpl(${TYPE_OR_TEMPLATE}[] array, int arrayOffset, BigInteger ibaStart, int length) throws IOException {
            ila.get(array, arrayOffset, ibaStart.longValueExact(), length);
        }

        @Override
        protected void closeImpl() throws IOException {
            ila.close();
        }
    }
}
