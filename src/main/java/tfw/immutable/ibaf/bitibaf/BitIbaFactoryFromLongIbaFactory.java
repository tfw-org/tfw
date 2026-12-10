package tfw.immutable.ibaf.bitibaf;

import java.io.IOException;
import java.math.BigInteger;
import tfw.check.Arguments;
import tfw.immutable.iba.bitiba.BitIbaFromLongIba;
import tfw.immutable.iba.longiba.LongIba;
import tfw.immutable.ibaf.longibaf.LongIbaFactory;

public final class BitIbaFactoryFromLongIbaFactory {
    private BitIbaFactoryFromLongIbaFactory() {}

    public static BitIbaFactory create(
            final LongIbaFactory longIbaFactory, final int firstLongOffsetInBits, final BigInteger lengthInBits) {
        Arguments.checkNotNull(longIbaFactory, "longIbaFactory");

        return () -> {
            final LongIba longIba = longIbaFactory.create();

            try {
                return BitIbaFromLongIba.create(longIba, firstLongOffsetInBits, lengthInBits);
            } catch (final IOException | RuntimeException exception) {
                if (longIba != null) {
                    try {
                        longIba.close();
                    } catch (final IOException | RuntimeException closeException) {
                        // Identity comparison is required because Throwable.addSuppressed() forbids self-suppression.
                        if (closeException != exception) {
                            exception.addSuppressed(closeException);
                        }
                    }
                }

                throw exception;
            }
        };
    }
}
