package tfw.immutable.iba.byteiba;

import tfw.immutable.ila.byteila.ByteIlaFromArray;

public final class ByteIbaFromByteArray {
    private ByteIbaFromByteArray() {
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
    public static ByteIba create(byte[] array) {
        return ByteIbaFromByteIla.create(ByteIlaFromArray.create(array));
    }
}
// AUTO GENERATED FROM TEMPLATE
