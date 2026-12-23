package tfw.immutable.iba.bitiba;

import java.io.IOException;
import java.math.BigInteger;
import tfw.check.Arguments;
import tfw.immutable.Bit;
import tfw.immutable.iba.longiba.LongIba;
import tfw.immutable.ila.bitila.BitIlaUtil;

public final class BitIbaFromLongIba {
    private static final BigInteger LONG_SIZE = BigInteger.valueOf(Long.SIZE);
    private static final BigInteger LONG_SIZE_MINUS_ONE = LONG_SIZE.subtract(BigInteger.ONE);

    private BitIbaFromLongIba() {}

    public static BitIba create(final LongIba longIba, final int firstLongOffsetInBits, final BigInteger lengthInBits)
            throws IOException {
        return new BitIbaImpl(longIba, firstLongOffsetInBits, lengthInBits);
    }

    static long getMaxChunkLengthInBits(final int sourceOffsetInBits) {
        final long leadingLongCount = (sourceOffsetInBits + Long.SIZE - 1) / Long.SIZE;
        return Bit.MAX_BITS_IN_ARRAY - leadingLongCount * Long.SIZE;
    }

    static void copyChunks(
            final LongIba longIba,
            final long[] array,
            final long destinationOffsetInBits,
            final BigInteger sourceStartInLongs,
            final int sourceOffsetInBits,
            final long lengthInBits,
            final long maxChunkLengthInBits)
            throws IOException {
        BigInteger currentSourceStartInLongs = sourceStartInLongs;
        long currentDestinationOffsetInBits = destinationOffsetInBits;
        long remainingLengthInBits = lengthInBits;

        while (remainingLengthInBits > 0) {
            final long chunkLengthInBits = Math.min(remainingLengthInBits, maxChunkLengthInBits);
            final int chunkLengthInLongs = requiredLengthInLongs(
                            sourceOffsetInBits, BigInteger.valueOf(chunkLengthInBits))
                    .intValueExact();
            final long[] tempArray = new long[chunkLengthInLongs];

            longIba.get(tempArray, 0, currentSourceStartInLongs, chunkLengthInLongs);

            BitIlaUtil.copy(array, currentDestinationOffsetInBits, tempArray, sourceOffsetInBits, chunkLengthInBits);

            currentSourceStartInLongs =
                    currentSourceStartInLongs.add(BigInteger.valueOf(chunkLengthInBits / Long.SIZE));
            currentDestinationOffsetInBits += chunkLengthInBits;
            remainingLengthInBits -= chunkLengthInBits;
        }
    }

    private static BigInteger requiredLengthInLongs(final int offsetInBits, final BigInteger lengthInBits) {
        if (lengthInBits.signum() == 0) {
            return BigInteger.ZERO;
        }

        return lengthInBits
                .divide(LONG_SIZE)
                .add(BigInteger.valueOf(offsetInBits)
                        .add(lengthInBits.remainder(LONG_SIZE))
                        .add(LONG_SIZE_MINUS_ONE)
                        .divide(LONG_SIZE));
    }

    private static class BitIbaImpl extends AbstractBitIba {
        private final LongIba longIba;
        private final int firstLongOffsetInBits;
        private final BigInteger lengthInBits;

        private BitIbaImpl(final LongIba longIba, final int firstLongOffsetInBits, final BigInteger lengthInBits)
                throws IOException {
            Arguments.checkNotNull(longIba, "longIba");
            Arguments.checkGreaterThanOrEqual(firstLongOffsetInBits, "firstLongOffsetInBits", 0);
            Arguments.checkLessThanOrEqual(firstLongOffsetInBits, "firstLongOffsetInBits", 63);
            Arguments.checkNotNull(lengthInBits, "lengthInBits");
            Arguments.checkGreaterThanOrEqual(lengthInBits, "lengthInBits", BigInteger.ZERO);

            final BigInteger requiredLongCount = requiredLengthInLongs(firstLongOffsetInBits, lengthInBits);

            if (requiredLongCount.signum() > 0) {
                Arguments.checkLessThanOrEqual(requiredLongCount, "requiredLongCount", longIba.length());
            }

            this.longIba = longIba;
            this.firstLongOffsetInBits = firstLongOffsetInBits;
            this.lengthInBits = lengthInBits;
        }

        @Override
        protected void closeImpl() throws IOException {
            longIba.close();
        }

        @Override
        protected BigInteger lengthInBitsImpl() throws IOException {
            return lengthInBits;
        }

        @Override
        protected void getImpl(
                final long[] array,
                final long arrayOffsetInBits,
                final BigInteger ibaStartInBits,
                final long lengthInBits)
                throws IOException {
            final BigInteger sourceStartInLongs = ibaStartInBits.divide(LONG_SIZE);
            final int sourceOffsetInBits =
                    firstLongOffsetInBits + ibaStartInBits.remainder(LONG_SIZE).intValueExact();
            final long maxChunkLengthInBits = getMaxChunkLengthInBits(sourceOffsetInBits);

            copyChunks(
                    longIba,
                    array,
                    arrayOffsetInBits,
                    sourceStartInLongs,
                    sourceOffsetInBits,
                    lengthInBits,
                    maxChunkLengthInBits);
        }
    }
}
