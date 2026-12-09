// booleanibaf,byteibaf,charibaf,doubleibaf,floatibaf,intibaf,longibaf,objectibaf,shortibaf
package ${PACKAGE};

import java.io.IOException;
import tfw.immutable.iba.${LOWER_NAME}iba.${NAME}Iba;

/**
 * This interface defines a factory that creates ${NAME}Iba objects.
 */
public interface ${NAME}IbaFactory${TEMPLATE} {
    /**
     * Create a ${NAME}Iba object.
     *
     * @return the ${NAME}Iba object.
     */
    ${NAME}Iba${TEMPLATE} create() throws IOException;
}
