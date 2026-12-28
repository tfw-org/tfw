package tfw.immutable.iba.booleaniba;

import tfw.immutable.ila.booleanila.BooleanIlaFromArray;

public final class BooleanIbaFromBooleanArray {
    private BooleanIbaFromBooleanArray() {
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
    public static BooleanIba create(boolean[] array) {
        return BooleanIbaFromBooleanIla.create(BooleanIlaFromArray.create(array));
    }
}
// AUTO GENERATED FROM TEMPLATE
