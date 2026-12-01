package tfw.immutable.ilaf.bitilaf;

import java.io.IOException;
import tfw.check.Argument;
import tfw.immutable.ila.bitila.BitIlaFromLongIla;
import tfw.immutable.ila.longila.LongIla;
import tfw.immutable.ilaf.longilaf.LongIlaFactory;

public class BitIlaFactoryFromLongIlaFactory {
    private BitIlaFactoryFromLongIlaFactory() {}

    public static BitIlaFactory create(
            final LongIlaFactory longIlaFactory, final int firstLongOffsetInBits, final long lengthInBits) {
        Argument.assertNotNull(longIlaFactory, "longIlaFactory");

        return () -> {
            final LongIla longIla = longIlaFactory.create();

            try {
                return BitIlaFromLongIla.create(longIla, firstLongOffsetInBits, lengthInBits);
            } catch (final RuntimeException exception) {
                if (longIla != null) {
                    try {
                        longIla.close();
                    } catch (final IOException | RuntimeException closeException) {
                        exception.addSuppressed(closeException);
                    }
                }

                throw exception;
            }
        };
    }
}
