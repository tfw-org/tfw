package tfw.immutable.ila.bitila;

import java.io.IOException;
import tfw.check.Argument;
import tfw.immutable.Bit;
import tfw.immutable.ila.longila.LongIla;

public final class BitIlaFromLongIla {
    private BitIlaFromLongIla() {}

    public static BitIla create(final LongIla longIla, final int firstLongOffsetInBits, final long lengthInBits) {
        Argument.assertNotNull(longIla, "longIla");
        Argument.assertNotLessThan(firstLongOffsetInBits, 0, "firstLongOffsetInBits");
        Argument.assertNotGreaterThan(firstLongOffsetInBits, 63, "firstLongOffsetInBits");
        Argument.assertNotLessThan(lengthInBits, 0, "lengthInBits");

        final long requiredLongCount = requiredLengthInLongs(firstLongOffsetInBits, lengthInBits);

        if (requiredLongCount > 0) {
            try {
                Argument.assertNotGreaterThan(
                        requiredLongCount, longIla.length(), "requiredLongCount", "longIla.length()");
            } catch (final IOException exception) {
                throw new IllegalArgumentException("Could not get longIla length!", exception);
            }
        }

        return new BitIlaImpl(longIla, firstLongOffsetInBits, lengthInBits);
    }

    private static class BitIlaImpl extends AbstractBitIla {
        private final LongIla longIla;
        private final int firstLongOffsetInBits;
        private final long lengthInBits;

        public BitIlaImpl(final LongIla longIla, final int firstLongOffsetInBits, final long lengthInBits) {
            this.longIla = longIla;
            this.firstLongOffsetInBits = firstLongOffsetInBits;
            this.lengthInBits = lengthInBits;
        }

        @Override
        protected long lengthInBitsImpl() throws IOException {
            return lengthInBits;
        }

        @Override
        protected void getImpl(
                final long[] array, final long arrayOffsetInBits, final long ilaStartInBits, final long lengthInBits)
                throws IOException {
            long sourceStartInLongs = ilaStartInBits / Long.SIZE;
            final int sourceOffsetInBits = firstLongOffsetInBits + (int) (ilaStartInBits % Long.SIZE);
            final long leadingLongCount = (sourceOffsetInBits + Long.SIZE - 1) / Long.SIZE;
            final long maxChunkLengthInBits = Bit.MAX_BITS_IN_ARRAY - leadingLongCount * Long.SIZE;

            long destinationOffsetInBits = arrayOffsetInBits;
            long remainingLengthInBits = lengthInBits;

            while (remainingLengthInBits > 0) {
                final long chunkLengthInBits = Math.min(remainingLengthInBits, maxChunkLengthInBits);
                final int chunkLengthInLongs = (int) requiredLengthInLongs(sourceOffsetInBits, chunkLengthInBits);
                final long[] tempArray = new long[chunkLengthInLongs];

                longIla.get(tempArray, 0, sourceStartInLongs, chunkLengthInLongs);

                BitIlaUtil.copy(array, destinationOffsetInBits, tempArray, sourceOffsetInBits, chunkLengthInBits);

                sourceStartInLongs += chunkLengthInBits / Long.SIZE;
                destinationOffsetInBits += chunkLengthInBits;
                remainingLengthInBits -= chunkLengthInBits;
            }
        }

        @Override
        public void closeImpl() throws IOException {
            longIla.close();
        }
    }

    private static long requiredLengthInLongs(final int offsetInBits, final long lengthInBits) {
        if (lengthInBits == 0) {
            return 0;
        }

        return lengthInBits / Long.SIZE + (offsetInBits + lengthInBits % Long.SIZE + Long.SIZE - 1) / Long.SIZE;
    }
}
