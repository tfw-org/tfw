package tfw.immutable.iba.chariba;

import tfw.immutable.ila.charila.CharIlaFromArray;

public final class CharIbaFromCharArray {
    private CharIbaFromCharArray() {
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
    public static CharIba create(char[] array) {
        return CharIbaFromCharIla.create(CharIlaFromArray.create(array));
    }
}
// AUTO GENERATED FROM TEMPLATE
