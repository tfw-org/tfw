package tfw.immutable.ibaf.bitibaf;

import java.math.BigInteger;
import tfw.immutable.iba.bitiba.BitIbaFromLongArray;

public final class BitIbaFactoryFromLongArray {
    private BitIbaFactoryFromLongArray() {
        // non-instantiable class
    }

    public static BitIbaFactory create(
            final long[] array, final int firstLongOffsetInBits, final BigInteger lengthInBits) {
        return () -> BitIbaFromLongArray.create(array, firstLongOffsetInBits, lengthInBits);
    }
}
