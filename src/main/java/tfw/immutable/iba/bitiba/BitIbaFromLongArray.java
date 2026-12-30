package tfw.immutable.iba.bitiba;

import java.io.IOException;
import java.math.BigInteger;
import tfw.immutable.ila.longila.LongIlaFromArray;

public final class BitIbaFromLongArray {
    private BitIbaFromLongArray() {
        // non-instantiable class
    }

    public static BitIba create(final long[] array, final int firstLongOffsetInBits, final BigInteger lengthInBits)
            throws IOException {
        return BitIbaFromLongIla.create(LongIlaFromArray.create(array), firstLongOffsetInBits, lengthInBits);
    }
}
