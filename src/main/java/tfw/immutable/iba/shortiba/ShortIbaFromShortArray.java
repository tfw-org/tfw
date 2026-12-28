package tfw.immutable.iba.shortiba;

import tfw.immutable.ila.shortila.ShortIlaFromArray;

public final class ShortIbaFromShortArray {
    private ShortIbaFromShortArray() {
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
    public static ShortIba create(short[] array) {
        return ShortIbaFromShortIla.create(ShortIlaFromArray.create(array));
    }
}
// AUTO GENERATED FROM TEMPLATE
