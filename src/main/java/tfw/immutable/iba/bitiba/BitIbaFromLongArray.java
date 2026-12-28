package tfw.immutable.iba.bitiba;

import java.io.IOException;
import java.math.BigInteger;
import tfw.immutable.iba.longiba.LongIbaFromLongIla;
import tfw.immutable.ila.longila.LongIlaFromArray;

public final class BitIbaFromLongArray {
    private BitIbaFromLongArray() {
        // non-instantiable class
    }

    public static BitIba create(final long[] array, final int firstLongOffsetInBits, final BigInteger lengthInBits)
            throws IOException {
        return BitIbaFromLongIba.create(
                LongIbaFromLongIla.create(LongIlaFromArray.create(array)), firstLongOffsetInBits, lengthInBits);
    }
}
