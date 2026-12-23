package tfw.immutable.ila.bitila;

import java.io.IOException;
import tfw.check.Argument;
import tfw.check.Arguments;
import tfw.check.ClosedManager;
import tfw.immutable.Bit;

public abstract class AbstractBitIla implements BitIla {
    private static final String LENGTH = "length";

    protected abstract void closeImpl() throws IOException;

    protected abstract void getImpl(
            final long[] array, final long arrayOffsetInBits, final long ilaStartInBits, final long lengthInBits)
            throws IOException;

    protected abstract long lengthInBitsImpl() throws IOException;

    private final ClosedManager closedManager = new ClosedManager();

    @Override
    public final long lengthInBits() throws IOException {
        checkClosed();

        return lengthInBitsImpl();
    }

    @Override
    public final void get(
            final long[] array, final long arrayOffsetInBits, final long ilaStartInBits, final long lengthInBits)
            throws IOException {
        checkClosed();

        Argument.assertNotNull(array, "array");

        final long arrayLengthInBits = BitIlaUtil.validateArrayLength(array.length, "array.length") * (long) Long.SIZE;

        Argument.assertNotLessThan(arrayOffsetInBits, 0, "offset");
        Argument.assertNotGreaterThan(
                arrayOffsetInBits, Bit.MAX_BITS_IN_ARRAY, "arrayOffsetInBits", "MAX_BITS_IN_ARRAY");
        Argument.assertNotLessThan(lengthInBits, 0, LENGTH);
        Argument.assertNotGreaterThan(lengthInBits, Bit.MAX_BITS_IN_ARRAY, "lengthInBits", "MAX_BITS_IN_ARRAY");

        Argument.assertNotGreaterThan(arrayOffsetInBits, arrayLengthInBits, "offset", "arrayLengthInBits");
        Arguments.checkLessThanOrEqual(lengthInBits, LENGTH, arrayLengthInBits - arrayOffsetInBits);
        Argument.assertNotLessThan(ilaStartInBits, 0, "start");

        final long ilaLengthInBits = lengthInBits();

        Argument.assertNotGreaterThan(ilaStartInBits, ilaLengthInBits, "start", "Ila.lengthInBits()");
        Arguments.checkLessThanOrEqual(
                lengthInBits, LENGTH, ilaLengthInBits - ilaStartInBits, "Ila.lengthInBits()-start");

        if (lengthInBits == 0) {
            return;
        }

        getImpl(array, arrayOffsetInBits, ilaStartInBits, lengthInBits);
    }

    @Override
    public final void close() throws IOException {
        if (closedManager.close()) {
            closeImpl();
        }
    }

    protected void checkClosed() {
        closedManager.checkClosed();
    }
}
