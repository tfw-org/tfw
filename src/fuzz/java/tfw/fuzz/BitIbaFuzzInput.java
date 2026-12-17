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
        int firstLongOffsetInBits = data.consumeInt();

        byte[] bitLengthBytes = data.consumeBytes(64);
        BigInteger bitLength = bitLengthBytes.length == 0 ? BigInteger.ZERO : new BigInteger(bitLengthBytes);

        long arrayOffsetInBits = data.consumeLong();

        byte[] startInBitsBytes = data.consumeBytes(64);
        BigInteger startInBits = startInBitsBytes.length == 0 ? BigInteger.ZERO : new BigInteger(startInBitsBytes);

        long lengthInBits = data.consumeLong();

        return new BitIbaFuzzInput(
                sourceLength,
                destinationLength,
                firstLongOffsetInBits,
                bitLength,
                arrayOffsetInBits,
                startInBits,
                lengthInBits);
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
