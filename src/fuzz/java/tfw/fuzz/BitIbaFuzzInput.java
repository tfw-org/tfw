package tfw.fuzz;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import java.math.BigInteger;

public final class BitIbaFuzzInput {
    public static final int MAX_ARRAY_LENGTH = ArrayFuzzSupport.MAX_ARRAY_LENGTH;

    private final int sourceLength;
    private final int destinationLength;
    private final int firstLongOffsetInBits;
    private final BigInteger bitLength;
    private final long arrayOffsetInBits;
    private final BigInteger startInBits;
    private final long lengthInBits;

    private BitIbaFuzzInput(
            int sourceLength,
            int destinationLength,
            int firstLongOffsetInBits,
            BigInteger bitLength,
            long arrayOffsetInBits,
            BigInteger startInBits,
            long lengthInBits) {
        this.sourceLength = sourceLength;
        this.destinationLength = destinationLength;
        this.firstLongOffsetInBits = firstLongOffsetInBits;
        this.bitLength = bitLength;
        this.arrayOffsetInBits = arrayOffsetInBits;
        this.startInBits = startInBits;
        this.lengthInBits = lengthInBits;
    }

    public static BitIbaFuzzInput consume(FuzzedDataProvider data) {
        int sourceLength = data.consumeInt(0, MAX_ARRAY_LENGTH);
        int destinationLength = data.consumeInt(0, MAX_ARRAY_LENGTH);
        int firstLongOffsetInBits = data.consumeInt(0, Long.SIZE - 1);

        long availableBits = sourceLength * (long) Long.SIZE - firstLongOffsetInBits;
        int bitLength = data.consumeInt(0, (int) availableBits);

        if (data.consumeBoolean()) {
            long arrayOffsetInBits = data.consumeInt(0, destinationLength * Long.SIZE);
            long startInBits = data.consumeInt(0, bitLength);
            long maxLength =
                    Math.min(destinationLength * (long) Long.SIZE - arrayOffsetInBits, bitLength - startInBits);
            long lengthInBits = data.consumeInt(0, (int) maxLength);

            return new BitIbaFuzzInput(
                    sourceLength,
                    destinationLength,
                    firstLongOffsetInBits,
                    BigInteger.valueOf(bitLength),
                    arrayOffsetInBits,
                    BigInteger.valueOf(startInBits),
                    lengthInBits);
        }

        byte[] startBytes = data.consumeBytes(64);
        BigInteger startInBits = startBytes.length == 0 ? BigInteger.ZERO : new BigInteger(startBytes);

        return new BitIbaFuzzInput(
                sourceLength,
                destinationLength,
                firstLongOffsetInBits,
                BigInteger.valueOf(bitLength),
                data.consumeLong(),
                startInBits,
                data.consumeLong());
    }

    public int sourceLength() {
        return sourceLength;
    }

    public int destinationLength() {
        return destinationLength;
    }

    public int firstLongOffsetInBits() {
        return firstLongOffsetInBits;
    }

    public BigInteger bitLength() {
        return bitLength;
    }

    public long arrayOffsetInBits() {
        return arrayOffsetInBits;
    }

    public BigInteger startInBits() {
        return startInBits;
    }

    public long lengthInBits() {
        return lengthInBits;
    }

    @Override
    public String toString() {
        return "sourceLength=" + sourceLength
                + ", destinationLength=" + destinationLength
                + ", firstLongOffsetInBits=" + firstLongOffsetInBits
                + ", bitLength=" + bitLength
                + ", arrayOffsetInBits=" + arrayOffsetInBits
                + ", startInBits=" + startInBits
                + ", lengthInBits=" + lengthInBits;
    }
}
