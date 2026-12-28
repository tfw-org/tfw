package tfw.immutable.iba.floatiba;

import tfw.immutable.ila.floatila.FloatIlaFromArray;

public final class FloatIbaFromFloatArray {
    private FloatIbaFromFloatArray() {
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
    public static FloatIba create(float[] array) {
        return FloatIbaFromFloatIla.create(FloatIlaFromArray.create(array));
    }
}
// AUTO GENERATED FROM TEMPLATE
