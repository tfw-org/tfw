package tfw.fuzz;

public final class ArrayFuzzSupport {
    public static final int MAX_ARRAY_LENGTH = 512;

    private ArrayFuzzSupport() {}

    public static <A> void verifyGet(
            ArrayFuzzAdapter<A> adapter, A source, A before, A destination, int offset, int sourceIndex, int length) {
        int destinationLength = verifySameLength(adapter, before, destination);

        if (length == 0) {
            verifyUnchanged(adapter, before, destination);
            return;
        }

        for (int i = 0; i < length; i++) {
            adapter.assertElementEquals(source, sourceIndex + i, destination, offset + i);
        }

        int copyEnd = offset + length;

        for (int i = 0; i < destinationLength; i++) {

            if (i >= offset && i < copyEnd) {
                continue;
            }

            adapter.assertElementEquals(before, i, destination, i);
        }
    }

    public static <A> void verifyUnchanged(ArrayFuzzAdapter<A> adapter, A before, A actual) {
        int length = verifySameLength(adapter, before, actual);

        for (int i = 0; i < length; i++) {
            adapter.assertElementEquals(before, i, actual, i);
        }
    }

    private static <A> int verifySameLength(ArrayFuzzAdapter<A> adapter, A expected, A actual) {
        int expectedLength = adapter.length(expected);
        int actualLength = adapter.length(actual);

        if (expectedLength != actualLength) {
            throw new AssertionError("array lengths differ: expected=" + expectedLength + ", actual=" + actualLength);
        }

        return actualLength;
    }
}
