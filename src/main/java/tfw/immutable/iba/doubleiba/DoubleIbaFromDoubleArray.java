package tfw.immutable.iba.doubleiba;

import tfw.immutable.ila.doubleila.DoubleIlaFromArray;

public final class DoubleIbaFromDoubleArray {
    private DoubleIbaFromDoubleArray() {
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
    public static DoubleIba create(double[] array) {
        return DoubleIbaFromDoubleIla.create(DoubleIlaFromArray.create(array));
    }
}
// AUTO GENERATED FROM TEMPLATE
