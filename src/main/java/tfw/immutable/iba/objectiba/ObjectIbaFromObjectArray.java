package tfw.immutable.iba.objectiba;

import tfw.immutable.ila.objectila.ObjectIlaFromArray;

public final class ObjectIbaFromObjectArray {
    private ObjectIbaFromObjectArray() {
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
    public static <T> ObjectIba<T> create(T[] array) {
        return ObjectIbaFromObjectIla.create(ObjectIlaFromArray.create(array));
    }
}
// AUTO GENERATED FROM TEMPLATE
