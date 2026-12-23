package tfw.immutable.ila.bitila;

import java.io.Closeable;
import java.io.IOException;
import tfw.immutable.Bit;

/**
 * Defines an immutable bit array.
 */
public interface BitIla extends Closeable, Bit {
    /**
     * Returns the number of bits in this array.
     *
     * @return the number of bits.
     * @throws IOException if there is a problem determining the length.
     */
    long lengthInBits() throws IOException;

    /**
     * Copies bits into the supplied destination array.
     *
     * <p>The destination array and the requested operation must respect
     * {@link Bit#MAX_BITS_IN_ARRAY}.
     *
     * @param array the destination array.
     * @param arrayOffsetInBits the destination offset.
     * @param ilaStartInBits the source offset.
     * @param lengthInBits the number of bits to copy.
     * @throws IOException if there is a problem reading the bits.
     */
    void get(final long[] array, final long arrayOffsetInBits, final long ilaStartInBits, final long lengthInBits)
            throws IOException;
}
