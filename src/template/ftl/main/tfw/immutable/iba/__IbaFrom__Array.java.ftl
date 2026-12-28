// booleaniba,byteiba,chariba,doubleiba,floatiba,intiba,longiba,objectiba,shortiba
package ${PACKAGE};

import tfw.immutable.ila.${LOWER_NAME}ila.${NAME}IlaFromArray;

public final class ${NAME}IbaFrom${NAME}Array {
    private ${NAME}IbaFrom${NAME}Array() {
        // non-instantiable class
    }

    /**
     * Creates an immutable array backed by the supplied array.
     *
     * <p>The supplied array is not copied. Ownership of the array is
     * transferred to the returned IBA. The returned IBA closes the
     * intermediate ILA when it is closed.
     *
     * @param array the array whose ownership is transferred to the returned IBA
     * @return an IBA backed by the supplied array
     */
    public static ${TEMPLATE_SPACE}${NAME}Iba${TEMPLATE} create(${TYPE_OR_TEMPLATE}[] array) {
        return ${NAME}IbaFrom${NAME}Ila.create(${NAME}IlaFromArray.create(array));
    }
}
