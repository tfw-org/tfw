package tfw.immutable.iba.intiba;

import tfw.immutable.ila.intila.IntIlaFromArray;

public final class IntIbaFromIntArray {
    private IntIbaFromIntArray() {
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
    public static IntIba create(int[] array) {
        return IntIbaFromIntIla.create(IntIlaFromArray.create(array));
    }
}
// AUTO GENERATED FROM TEMPLATE
