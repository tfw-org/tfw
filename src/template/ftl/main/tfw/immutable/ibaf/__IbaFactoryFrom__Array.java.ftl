// booleanibaf,byteibaf,charibaf,doubleibaf,floatibaf,intibaf,longibaf,objectibaf,shortibaf
package ${PACKAGE};

import tfw.immutable.iba.${LOWER_NAME}iba.${NAME}IbaFrom${NAME}Array;

public final class ${NAME}IbaFactoryFrom${NAME}Array {
    private ${NAME}IbaFactoryFrom${NAME}Array() {
        // non-instantiable class
    }

    /**
     * Creates a factory that produces immutable arrays backed by the
     * specified array.
     *
     * <p>The supplied array is not copied. Ownership of the array is
     * transferred to the returned factory. Every IBA created by the
     * factory uses the same backing array.
     *
     * <p>If the caller needs to retain and use the original array, a clone
     * should be passed instead.
     *
     * @param array the array whose ownership is transferred to the returned factory
     * @return a factory that produces IBAs backed by the supplied array
     */
    public static ${TEMPLATE_SPACE}${NAME}IbaFactory${TEMPLATE} create(${TYPE_OR_TEMPLATE}[] array) {
        return () -> ${NAME}IbaFrom${NAME}Array.create(array);
    }
}
