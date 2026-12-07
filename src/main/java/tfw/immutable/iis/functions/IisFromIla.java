package tfw.immutable.iis.functions;

import java.io.IOException;
import tfw.check.Argument;
import tfw.immutable.ila.ImmutableLongArray;

/**
 * Provides the common implementation for an IIS backed by an ILA.
 *
 * @param <A> the type of array used to read elements from the ILA.
 */
public final class IisFromIla<A> {
    /**
     * Performs the type-specific read from an ILA.
     *
     * @param <A> the type of array used to receive the elements.
     */
    @FunctionalInterface
    public interface IlaReader<A> {
        /**
         * Reads elements from the ILA into the supplied array.
         *
         * @param array the destination array.
         * @param offset the destination array offset.
         * @param ilaStart the starting index in the ILA.
         * @param length the number of elements to read.
         * @throws IOException if an I/O error occurs.
         */
        void typedRead(A array, int offset, long ilaStart, int length) throws IOException;
    }

    private final ImmutableLongArray ila;
    private final IlaReader<A> ilaReader;

    private long index = 0;

    /**
     * Creates an IIS implementation backed by the supplied ILA.
     *
     * @param ila the ILA providing the elements.
     * @param ilaReader the type-specific reader.
     */
    public IisFromIla(final ImmutableLongArray ila, final IlaReader<A> ilaReader) {
        Argument.assertNotNull(ila, "ila");
        Argument.assertNotNull(ilaReader, "ilaReader");

        this.ila = ila;
        this.ilaReader = ilaReader;
    }

    /**
     * Closes this IIS implementation.
     *
     * @throws IOException if determining the ILA length fails.
     */
    public void close() throws IOException {
        index = ila.length();
    }

    /**
     * Reads elements from the ILA.
     *
     * @param array the destination array.
     * @param offset the destination array offset.
     * @param length the maximum number of elements to read.
     * @return the number of elements read, or -1 at end of stream.
     * @throws IOException if an I/O error occurs.
     */
    public int read(final A array, final int offset, final int length) throws IOException {
        if (length == 0) {
            return 0;
        }
        if (index == ila.length()) {
            return -1;
        }

        final int elementsToGet = (int) Math.min(ila.length() - index, length);

        ilaReader.typedRead(array, offset, index, elementsToGet);

        index += elementsToGet;

        return elementsToGet;
    }

    /**
     * Skips elements in the ILA.
     *
     * @param n the maximum number of elements to skip.
     * @return the number of elements skipped, or -1 at end of stream.
     * @throws IOException if an I/O error occurs.
     */
    public long skip(final long n) throws IOException {
        if (n < 1) {
            return 0;
        }
        if (index == ila.length()) {
            return -1;
        }

        final long originalIndex = index;

        index += Math.min(n, ila.length() - index);

        return index - originalIndex;
    }
}
