package tfw.immutable.ibaf.bitibaf;

import java.math.BigInteger;
import tfw.check.Arguments;
import tfw.immutable.iba.bitiba.BitIbaFromLongIba;
import tfw.immutable.ibaf.longibaf.LongIbaFactory;

public class BitIbaFactoryFromLongIbaFactory {
    private BitIbaFactoryFromLongIbaFactory() {}

    public static BitIbaFactory create(
            final LongIbaFactory longIbaFactory, final int firstLongOffsetInBits, final BigInteger lengthInBits) {
        Arguments.checkNotNull(longIbaFactory, "longIbaFactory");

        return () -> BitIbaFromLongIba.create(longIbaFactory.create(), firstLongOffsetInBits, lengthInBits);
    }
}
