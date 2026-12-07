// booleaniis,byteiis,chariis,doubleiis,floatiis,intiis,longiis,objectiis,shortiis
package ${PACKAGE};

import java.io.IOException;
import tfw.immutable.iis.functions.IisFromIla;
import tfw.immutable.ila.${LOWERCASE}ila.${NAME}Ila;

public final class ${NAME}IisFrom${NAME}Ila {
    private ${NAME}IisFrom${NAME}Ila() {}

    public static ${TEMPLATE_SPACE}${NAME}Iis${TEMPLATE} create(final ${NAME}Ila${TEMPLATE} ila) {
        return new ${NAME}IisImpl${DIAMOND}(ila);
    }

    private static class ${NAME}IisImpl${TEMPLATE} extends Abstract${NAME}Iis${TEMPLATE} {
        private final IisFromIla<${TYPE_OR_TEMPLATE}[]> iisFromIla;

        public ${NAME}IisImpl(final ${NAME}Ila${TEMPLATE} ila) {
            iisFromIla = new IisFromIla<>(
                    ila, (array, offset, ilaStart, length) -> ila.get(array, offset, ilaStart, length));
        }

        @Override
        protected void closeImpl() throws IOException {
            iisFromIla.close();
        }

        @Override
        protected int readImpl(${TYPE_OR_TEMPLATE}[] array, int offset, int length) throws IOException {
            return iisFromIla.read(array, offset, length);
        }

        @Override
        protected long skipImpl(long n) throws IOException {
            return iisFromIla.skip(n);
        }
    }
}
