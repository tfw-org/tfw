package tfw.immutable.ibaf.bitibaf;

import java.math.BigInteger;
import tfw.check.Arguments;
import tfw.immutable.iba.bitiba.BitIbaFromLongIla;
import tfw.immutable.ilaf.longilaf.LongIlaFactory;

public final class BitIbaFactoryFromLongIlaFactory {
    private BitIbaFactoryFromLongIlaFactory() {
        // non-instantiable class
    }

    /**
     * Creates a BitIbaFactory backed by a LongIlaFactory.
     *
     * <p>Each BitIba created by the returned factory takes ownership of the
     * LongIla created by the supplied factory.
     *
     * @param longIlaFactory the factory supplying the backing LongIla objects
     * @param firstLongOffsetInBits the bit offset into the first long
     * @param lengthInBits the length of each BitIba in bits
     * @return the BitIbaFactory
     */
    public static BitIbaFactory create(
            final LongIlaFactory longIlaFactory, final int firstLongOffsetInBits, final BigInteger lengthInBits) {
        Arguments.checkNotNull(longIlaFactory, "longIlaFactory");

        return () -> BitIbaFromLongIla.create(longIlaFactory.create(), firstLongOffsetInBits, lengthInBits);
    }
}
