package tfw.immutable.iba.bitiba;

import java.io.Closeable;
import java.io.IOException;
import java.math.BigInteger;
import tfw.immutable.Bit;

public interface BitIba extends Closeable, Bit {
    BigInteger lengthInBits() throws IOException;

    /**
     * Copies bits into the supplied destination array.
     *
     * <p>The destination array and the requested operation must respect
     * {@link Bit#MAX_BITS_IN_ARRAY}. The logical length of this immutable
     * bit array is not restricted by this limit.
     */
    void get(final long[] array, final long arrayOffsetInBits, final BigInteger ilaStartInBits, long lengthInBits)
            throws IOException;
}
