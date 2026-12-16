package tfw.fuzz;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import java.math.BigInteger;

public final class IbaFuzzInput {
    public static final int MAX_ARRAY_LENGTH = ArrayFuzzSupport.MAX_ARRAY_LENGTH;
    private static final int MAX_START_BYTES = 64;

    private final int sourceLength;
    private final int destinationLength;
    private final int offset;
    private final BigInteger start;
    private final int length;

    private IbaFuzzInput(int sourceLength, int destinationLength, int offset, BigInteger start, int length) {
        this.sourceLength = sourceLength;
        this.destinationLength = destinationLength;
        this.offset = offset;
        this.start = start;
        this.length = length;
    }

    public static IbaFuzzInput consume(FuzzedDataProvider data) {
        byte[] startBytes = data.consumeBytes(MAX_START_BYTES);
        BigInteger start = startBytes.length == 0 ? BigInteger.ZERO : new BigInteger(startBytes);

        return new IbaFuzzInput(
                data.consumeInt(0, MAX_ARRAY_LENGTH),
                data.consumeInt(0, MAX_ARRAY_LENGTH),
                data.consumeInt(),
                start,
                data.consumeInt());
    }

    public int sourceLength() {
        return sourceLength;
    }

    public int destinationLength() {
        return destinationLength;
    }

    public int offset() {
        return offset;
    }

    public BigInteger start() {
        return start;
    }

    public int length() {
        return length;
    }

    @Override
    public String toString() {
        return "sourceLength=" + sourceLength
                + ", destinationLength=" + destinationLength
                + ", offset=" + offset
                + ", start=" + start
                + ", length=" + length;
    }
}
