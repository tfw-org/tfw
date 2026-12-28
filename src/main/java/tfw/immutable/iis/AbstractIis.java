package tfw.immutable.iis;

import java.io.IOException;
import java.math.BigInteger;
import tfw.check.Arguments;
import tfw.check.ClosedManager;

public abstract class AbstractIis {
    private static final BigInteger NEGATIVE_ONE = BigInteger.valueOf(-1);
    private static final BigInteger ZERO = BigInteger.valueOf(0);
    private static final String OFFSET = "offset";
    private static final String LENGTH = "length";

    /**
     * This method replaces the actual close method.
     *
     * @throws IOException if something happens while trying to read the bytes.
     */
    protected abstract void closeImpl() throws IOException;

    /**
     * This method replaces the actual skip method and is called after parameter validation.
     *
     * @param n the number of bytes to skip.
     * @return the number of bytes skipped.
     * @throws IOException if something happens while trying to skip the bytes.
     */
    protected abstract long skipImpl(long n) throws IOException;

    private final ClosedManager closedManager = new ClosedManager();

    public final void close() throws IOException {
        if (closedManager.close()) {
            closeImpl();
        }
    }

    protected final BigInteger readCheck(final int arrayLength, final int offset, final int length) {
        Arguments.checkGreaterThanOrEqual(arrayLength, "arrayLength", 0);
        Arguments.checkGreaterThanOrEqual(offset, OFFSET, 0);
        Arguments.checkGreaterThanOrEqual(length, LENGTH, 0);
        Arguments.checkLessThanOrEqual(offset, OFFSET, arrayLength);
        Arguments.checkLessThanOrEqual(length, LENGTH, arrayLength - offset);

        return readStateCheck(length);
    }

    /**
     * Retains compatibility with subclasses using the original readCheck signature.
     *
     * @param array the destination array.
     * @param offset the destination array offset.
     * @param length the number of elements to read.
     * @return the read result when no elements should be read, or null otherwise.
     */
    protected final BigInteger readCheck(final Object array, final int offset, final int length) {
        Arguments.checkNotNull(array, "array");
        Arguments.checkGreaterThanOrEqual(offset, OFFSET, 0);
        Arguments.checkGreaterThanOrEqual(length, LENGTH, 0);

        return readStateCheck(length);
    }

    private BigInteger readStateCheck(final int length) {
        if (length == 0) {
            return ZERO;
        }
        if (closedManager.isClosed()) {
            return NEGATIVE_ONE;
        }

        return null;
    }

    public final long skip(final long n) throws IOException {
        if (closedManager.isClosed() || n <= 0) {
            return 0;
        }

        return skipImpl(n);
    }
}
