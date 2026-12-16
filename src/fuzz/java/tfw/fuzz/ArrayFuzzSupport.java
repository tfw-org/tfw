package tfw.fuzz;

public final class ArrayFuzzSupport {

    private ArrayFuzzSupport() {}

    public static <A> void verifyGet(
            ArrayFuzzAdapter<A> adapter,
            A source,
            A before,
            A destination,
            int destinationLength,
            int offset,
            int sourceIndex,
            int length) {

        if (length == 0) {
            verifyUnchanged(adapter, before, destination, destinationLength);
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

    public static <A> void verifyUnchanged(ArrayFuzzAdapter<A> adapter, A before, A actual, int length) {

        for (int i = 0; i < length; i++) {
            adapter.assertElementEquals(before, i, actual, i);
        }
    }
}
