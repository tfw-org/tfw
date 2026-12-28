package tfw.immutable.iba.longiba;

import tfw.immutable.ila.longila.LongIlaFromArray;

public final class LongIbaFromLongArray {
    private LongIbaFromLongArray() {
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
    public static LongIba create(long[] array) {
        return LongIbaFromLongIla.create(LongIlaFromArray.create(array));
    }
}
// AUTO GENERATED FROM TEMPLATE
