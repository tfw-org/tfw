package tfw.immutable.iis.functions;

import java.io.Closeable;
import java.io.IOException;
import tfw.check.Argument;
import tfw.check.Arguments;
import tfw.check.ClosedManager;
import tfw.immutable.ila.ImmutableLongArray;

/**
 * Provides the common implementation for an IIS backed by an ILA.
 *
 * @param <I> the type of ILA providing the elements.
 * @param <A> the type of array used to read elements from the ILA.
 */
public final class IisFromIla<I extends ImmutableLongArray, A> implements Closeable {
    /**
     * Performs the type-specific read from an ILA.
     *
     * @param <I> the type of ILA providing the elements.
     * @param <A> the type of array used to receive the elements.
     */
    @FunctionalInterface
    public interface IlaReader<I extends ImmutableLongArray, A> {
        /**
         * Reads elements from the ILA into the supplied array.
         *
         * @param ila the ILA providing the elements.
         * @param array the destination array.
         * @param offset the destination array offset.
         * @param ilaStart the starting index in the ILA.
         * @param length the number of elements to read.
         * @throws IOException if an I/O error occurs.
         */
        void typedRead(I ila, A array, int offset, long ilaStart, int length) throws IOException;
    }

    private final I ila;
    private final IlaReader<I, A> ilaReader;

    private long index = 0;
    private final ClosedManager closedManager = new ClosedManager();

    /**
     * Creates an IIS implementation backed by the supplied ILA.
     *
     * @param ila the ILA providing the elements.
     * @param ilaReader the type-specific reader.
     */
    public IisFromIla(final I ila, final IlaReader<I, A> ilaReader) {
        Argument.assertNotNull(ila, "ila");
        Argument.assertNotNull(ilaReader, "ilaReader");

        this.ila = ila;
        this.ilaReader = ilaReader;
    }

    /**
     * Closes this IIS implementation and its underlying ILA.
     *
     * @throws IOException if closing the ILA fails.
     */
    @Override
    public void close() throws IOException {
        if (closedManager.close()) {
            ila.close();
        }
    }

    /**
     * Reads elements from the ILA.
     *
     * @param array the destination array.
     * @param arrayLength the length of the destination array.
     * @param offset the destination array offset.
     * @param length the maximum number of elements to read.
     * @return the number of elements read, or -1 at end of stream.
     * @throws IOException if an I/O error occurs.
     */
    public int read(final A array, final int arrayLength, final int offset, final int length) throws IOException {
        Arguments.checkNotNull(array, "array");
        Argument.assertNotLessThan(arrayLength, 0, "arrayLength");
        Argument.assertNotLessThan(offset, 0, "offset");
        Argument.assertNotLessThan(length, 0, "length");
        Argument.assertNotGreaterThan(offset, arrayLength, "offset");
        Arguments.checkLessThanOrEqual(length, "length", arrayLength - offset);

        if (length == 0) {
            return 0;
        }
        if (closedManager.isClosed()) {
            return -1;
        }

        final long ilaLength = ila.length();

        if (index >= ilaLength) {
            return -1;
        }

        final int elementsToGet = (int) Math.min(ilaLength - index, length);

        ilaReader.typedRead(ila, array, offset, index, elementsToGet);

        index += elementsToGet;

        return elementsToGet;
    }

    /**
     * Skips elements in the ILA.
     *
     * @param n the maximum number of elements to skip.
     * @return the number of elements skipped, or 0 if no elements can be skipped.
     * @throws IOException if an I/O error occurs.
     */
    public long skip(final long n) throws IOException {
        if (closedManager.isClosed() || n <= 0) {
            return 0;
        }

        final long ilaLength = ila.length();

        if (index >= ilaLength) {
            return 0;
        }

        final long originalIndex = index;

        index += Math.min(n, ilaLength - index);

        return index - originalIndex;
    }
}
