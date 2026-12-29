package tfw.fuzz;

import java.io.IOException;
import java.math.BigInteger;
import tfw.immutable.Bit;
import tfw.immutable.iba.bitiba.BitIba;
import tfw.immutable.ibaf.bitibaf.BitIbaFactory;

public final class BitIbaFuzzHarness {
    private final String name;
    private final BitIbaFactoryCreator factoryCreator;

    @FunctionalInterface
    public interface BitIbaFactoryCreator {
        BitIbaFactory create(long[] source, BitIbaFuzzInput input);
    }

    public BitIbaFuzzHarness(String name, BitIbaFactoryCreator factoryCreator) {
        this.name = name;
        this.factoryCreator = factoryCreator;
    }

    public void fuzz(com.code_intelligence.jazzer.api.FuzzedDataProvider data) throws IOException {
        BitIbaFuzzInput input = BitIbaFuzzInput.consume(data);

        long[] source = new long[input.sourceLength()];
        initialize(source, data);

        long[] expectedSource = source.clone();

        BitIbaFactory factory = createFactory(source, input);

        if (!isValidFactory(input)) {
            verifyInvalidFactory(factory, input);
            return;
        }

        try (BitIba bitIba = factory.create()) {
            verifyLength(bitIba, input);
            verifyGet(bitIba, expectedSource, input, data);
            verifyNullDestination(bitIba, input);
            verifyClose(bitIba, input);
        }
    }

    private BitIbaFactory createFactory(long[] source, BitIbaFuzzInput input) {
        return factoryCreator.create(source, input);
    }

    private boolean isValidFactory(BitIbaFuzzInput input) {
        int offset = input.firstLongOffsetInBits();
        BigInteger bitLength = input.bitLength();

        if (offset < 0 || offset >= Long.SIZE) {
            return false;
        }

        if (bitLength.signum() < 0) {
            return false;
        }

        if (bitLength.signum() == 0) {
            return true;
        }

        BigInteger longSize = BigInteger.valueOf(Long.SIZE);
        BigInteger requiredLongCount = bitLength
                .divide(longSize)
                .add(BigInteger.valueOf(offset)
                        .add(bitLength.remainder(longSize))
                        .add(longSize.subtract(BigInteger.ONE))
                        .divide(longSize));

        return requiredLongCount.compareTo(BigInteger.valueOf(input.sourceLength())) <= 0;
    }

    private void verifyInvalidFactory(BitIbaFactory factory, BitIbaFuzzInput input) throws IOException {
        BitIba bitIba;

        try {
            bitIba = factory.create();
        } catch (IllegalArgumentException expected) {
            return;
        }

        try (BitIba ignored = bitIba) {
            throw failure(input, "factory accepted invalid arguments", null);
        }
    }

    private void initialize(long[] array, com.code_intelligence.jazzer.api.FuzzedDataProvider data) {
        for (int i = 0; i < array.length; i++) {
            switch (i & 7) {
                case 0:
                    array[i] = Long.MIN_VALUE;
                    break;
                case 1:
                    array[i] = Long.MAX_VALUE;
                    break;
                case 2:
                    array[i] = 0L;
                    break;
                case 3:
                    array[i] = -1L;
                    break;
                case 4:
                    array[i] = 1L;
                    break;
                default:
                    array[i] = data.consumeLong();
                    break;
            }
        }
    }

    private void verifyLength(BitIba bitIba, BitIbaFuzzInput input) throws IOException {
        BigInteger actual = bitIba.lengthInBits();

        if (!input.bitLength().equals(actual)) {
            throw failure(input, "incorrect bit length: expected=" + input.bitLength() + ", actual=" + actual, null);
        }
    }

    private void verifyGet(
            BitIba bitIba,
            long[] source,
            BitIbaFuzzInput input,
            com.code_intelligence.jazzer.api.FuzzedDataProvider data)
            throws IOException {
        long[] destination = new long[input.destinationLength()];

        for (int i = 0; i < destination.length; i++) {
            destination[i] = data.consumeLong();
        }

        long[] before = destination.clone();
        boolean valid = isValidGet(input);

        try {
            bitIba.get(destination, input.arrayOffsetInBits(), input.startInBits(), input.lengthInBits());

            if (!valid) {
                throw failure(input, "get() accepted invalid arguments", null);
            }

            verifySuccessfulGet(source, before, destination, input);

        } catch (IllegalArgumentException exception) {
            if (valid) {
                throw failure(input, "get() rejected valid arguments", exception);
            }

            verifyUnchanged(before, destination, input);
        }
    }

    private boolean isValidGet(BitIbaFuzzInput input) {
        long destinationLengthInBits = input.destinationLength() * (long) Long.SIZE;
        long offset = input.arrayOffsetInBits();
        long length = input.lengthInBits();
        BigInteger start = input.startInBits();

        if (offset < 0 || offset > Bit.MAX_BITS_IN_ARRAY) {
            return false;
        }

        if (length < 0 || length > Bit.MAX_BITS_IN_ARRAY) {
            return false;
        }

        if (offset > destinationLengthInBits) {
            return false;
        }

        if (length > destinationLengthInBits - offset) {
            return false;
        }

        if (start.signum() < 0 || start.compareTo(input.bitLength()) > 0) {
            return false;
        }

        if (input.destinationLength() > Bit.MAX_BITS_IN_ARRAY / Long.SIZE) {
            return false;
        }

        return BigInteger.valueOf(length).compareTo(input.bitLength().subtract(start)) <= 0;
    }

    private void verifySuccessfulGet(long[] source, long[] before, long[] actual, BitIbaFuzzInput input) {
        long sourceStart = input.firstLongOffsetInBits() + input.startInBits().longValueExact();
        long destinationStart = input.arrayOffsetInBits();
        long length = input.lengthInBits();

        for (long i = 0; i < actual.length * (long) Long.SIZE; i++) {
            if (i >= destinationStart && i < destinationStart + length) {
                long expectedBit = getBit(source, sourceStart + i - destinationStart);
                long actualBit = getBit(actual, i);

                if (expectedBit != actualBit) {
                    throw failure(
                            input,
                            "incorrect bit at destination offset " + i + ": expected=" + expectedBit + ", actual="
                                    + actualBit,
                            null);
                }
            } else if (getBit(before, i) != getBit(actual, i)) {
                throw failure(input, "destination changed outside requested range at bit " + i, null);
            }
        }
    }

    private long getBit(long[] array, long offsetInBits) {
        int wordIndex = (int) (offsetInBits / Long.SIZE);
        int bitIndex = (int) (offsetInBits % Long.SIZE);

        return (array[wordIndex] >>> (Long.SIZE - 1 - bitIndex)) & 1L;
    }

    private void verifyUnchanged(long[] before, long[] actual, BitIbaFuzzInput input) {
        if (!java.util.Arrays.equals(before, actual)) {
            throw failure(input, "destination changed after invalid get()", null);
        }
    }

    private void verifyNullDestination(BitIba bitIba, BitIbaFuzzInput input) {
        try {
            bitIba.get(null, 0, BigInteger.ZERO, 0);

            throw failure(input, "get(null, ...) was accepted", null);

        } catch (IllegalArgumentException expected) {
            // Correct.
        } catch (IOException exception) {
            throw failure(input, "get(null, ...) threw IOException", exception);
        }
    }

    private void verifyClose(BitIba bitIba, BitIbaFuzzInput input) {
        try {
            bitIba.close();
            bitIba.close();
        } catch (IOException exception) {
            throw failure(input, "close() threw IOException", exception);
        }

        try {
            bitIba.lengthInBits();

            throw failure(input, "lengthInBits() was accepted after close()", null);

        } catch (IllegalStateException expected) {
            // Correct.
        } catch (IOException exception) {
            throw failure(input, "lengthInBits() after close() threw IOException", exception);
        }

        try {
            bitIba.get(new long[1], 0, BigInteger.ZERO, 0);

            throw failure(input, "get() was accepted after close()", null);

        } catch (IllegalStateException expected) {
            // Correct.
        } catch (IOException exception) {
            throw failure(input, "get() after close() threw IOException", exception);
        }
    }

    private AssertionError failure(BitIbaFuzzInput input, String message, Throwable cause) {
        String fullMessage = name + ": " + message + " [" + input + "]";

        return cause == null ? new AssertionError(fullMessage) : new AssertionError(fullMessage, cause);
    }
}
