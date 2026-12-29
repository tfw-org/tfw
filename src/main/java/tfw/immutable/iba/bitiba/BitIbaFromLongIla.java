package tfw.immutable.iba.bitiba;

import java.io.IOException;
import java.math.BigInteger;
import tfw.check.CreationHelper;
import tfw.immutable.iba.longiba.LongIba;
import tfw.immutable.iba.longiba.LongIbaFromLongIla;
import tfw.immutable.ila.longila.LongIla;

/**
 * Creates a BitIba backed by a LongIla.
 */
public final class BitIbaFromLongIla {
    private BitIbaFromLongIla() {
        // non-instantiable class
    }

    /**
     * Creates a BitIba backed by the supplied LongIla.
     *
     * <p>Ownership of the supplied LongIla is transferred to the returned
     * BitIba. Closing the BitIba closes the LongIla. If creation fails,
     * the LongIla is closed.
     *
     * @param longIla the LongIla backing the BitIba
     * @param firstLongOffsetInBits the bit offset into the first long
     * @param lengthInBits the length of the BitIba in bits
     * @return the created BitIba
     * @throws IOException if an I/O error occurs
     */
    // java:S2095 - longIla transfers to the returned BitIba; CreationHelper closes it if creation fails.
    @SuppressWarnings("java:S2095")
    public static BitIba create(final LongIla longIla, final int firstLongOffsetInBits, final BigInteger lengthInBits)
            throws IOException {
        final LongIba longIba = LongIbaFromLongIla.create(longIla);

        return CreationHelper.create(
                () -> BitIbaFromLongIba.create(longIba, firstLongOffsetInBits, lengthInBits), longIba::close);
    }
}
