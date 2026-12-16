package tfw.fuzz;

import java.math.BigInteger;
import tfw.immutable.iba.ImmutableBigIntegerArray;

public final class IbaFuzzHarness<A, I extends ImmutableBigIntegerArray> {
    private final IbaFuzzSpec<A, I> spec;

    public IbaFuzzHarness(IbaFuzzSpec<A, I> spec) {
        this.spec = spec;
    }

    public void fuzz(com.code_intelligence.jazzer.api.FuzzedDataProvider data) throws Exception {
        IbaFuzzInput input = IbaFuzzInput.consume(data);

        ArrayFuzzAdapter<A> adapter = spec.adapter();

        A source = adapter.create(input.sourceLength());
        adapter.initialize(source);

        verifyNullCreate();

        I iba;

        try {
            iba = spec.create(source);
        } catch (Throwable t) {
            throw failure(input, "create(array) unexpectedly failed", t);
        }

        Throwable primaryFailure = null;

        try {
            verifyLength(iba, input);

            if (input.sourceLength() > 0) {
                verifyElement(iba, source, 0);
            }

            verifyFuzzedGet(iba, source, input);
            verifyNullDestination(iba, input);
            verifyClose(iba, adapter, input);

        } catch (Exception | Error t) {
            primaryFailure = t;
            throw t;

        } finally {
            try {
                iba.close();

            } catch (Exception | Error closeFailure) {

                if (primaryFailure != null) {
                    primaryFailure.addSuppressed(closeFailure);
                } else {
                    throw closeFailure;
                }
            }
        }
    }

    private void verifyNullCreate() {
        try {
            spec.create(null);

            throw new AssertionError(spec.name() + ": create(null) was accepted");

        } catch (IllegalArgumentException expected) {
            // Correct.
        } catch (AssertionError e) {
            throw e;
        } catch (Throwable t) {
            throw new AssertionError(
                    spec.name()
                            + ": create(null) threw "
                            + t.getClass().getName()
                            + " instead of IllegalArgumentException",
                    t);
        }
    }

    private void verifyLength(I iba, IbaFuzzInput input) throws Exception {
        BigInteger actual = spec.length(iba);
        BigInteger expected = BigInteger.valueOf(input.sourceLength());

        if (!expected.equals(actual)) {
            throw failure(input, "incorrect IBA length: expected=" + expected + ", actual=" + actual, null);
        }
    }

    private void verifyElement(I iba, A source, int index) throws Exception {
        ArrayFuzzAdapter<A> adapter = spec.adapter();

        A destination = adapter.create(1);
        adapter.initialize(destination);

        spec.get(iba, destination, 0, BigInteger.valueOf(index), 1);

        adapter.assertElementEquals(source, index, destination, 0);
    }

    private void verifyFuzzedGet(I iba, A source, IbaFuzzInput input) {
        ArrayFuzzAdapter<A> adapter = spec.adapter();

        boolean valid = isValidGet(
                BigInteger.valueOf(input.sourceLength()),
                input.destinationLength(),
                input.offset(),
                input.start(),
                input.length());

        A destination = adapter.create(input.destinationLength());
        adapter.initialize(destination);

        A before = adapter.copy(destination);

        try {
            spec.get(iba, destination, input.offset(), input.start(), input.length());

            if (!valid) {
                throw failure(input, "get() accepted invalid arguments", null);
            }

            verifySuccessfulGet(source, before, destination, input);

        } catch (IllegalArgumentException e) {

            if (valid) {
                throw failure(input, "get() rejected valid arguments", e);
            }

            verifyUnchanged(before, destination, input);

        } catch (Throwable t) {
            throw failure(input, "get() threw " + t.getClass().getName(), t);
        }
    }

    private void verifyNullDestination(I iba, IbaFuzzInput input) {
        try {
            spec.get(iba, null, input.offset(), input.start(), input.length());

            throw failure(input, "get(null, ...) was accepted", null);

        } catch (IllegalArgumentException expected) {
            // Correct.
        } catch (Throwable t) {
            throw failure(input, "get(null, ...) threw " + t.getClass().getName(), t);
        }
    }

    private void verifyClose(I iba, ArrayFuzzAdapter<A> adapter, IbaFuzzInput input) {
        try {
            iba.close();
        } catch (Throwable t) {
            throw failure(input, "close() threw " + t.getClass().getName(), t);
        }

        try {
            iba.close();
        } catch (Throwable t) {
            throw failure(input, "second close() threw " + t.getClass().getName(), t);
        }

        try {
            iba.length();

            throw failure(input, "length() was accepted after close()", null);

        } catch (IllegalStateException expected) {
            // Correct.
        } catch (Throwable t) {
            throw failure(
                    input,
                    "length() after close() threw " + t.getClass().getName() + " instead of IllegalStateException",
                    t);
        }

        A destination = adapter.create(1);
        adapter.initialize(destination);

        try {
            spec.get(iba, destination, 0, BigInteger.ZERO, 0);

            throw failure(input, "get() was accepted after close()", null);

        } catch (IllegalStateException expected) {
            // Correct.
        } catch (Throwable t) {
            throw failure(
                    input,
                    "get() after close() threw " + t.getClass().getName() + " instead of IllegalStateException",
                    t);
        }
    }

    private void verifySuccessfulGet(A source, A before, A destination, IbaFuzzInput input) {
        /*
         * A valid source range is bounded by sourceLength, which is a
         * Java array length. Conversion is therefore safe only here,
         * after the BigInteger range has been validated.
         */
        int sourceIndex = input.start().intValueExact();

        ArrayFuzzSupport.verifyGet(
                spec.adapter(), source, before, destination, input.offset(), sourceIndex, input.length());
    }

    private void verifyUnchanged(A before, A destination, IbaFuzzInput input) {
        ArrayFuzzSupport.verifyUnchanged(spec.adapter(), before, destination);
    }

    /*
     * Mirrors ImmutableBigIntegerArrayUtil.validateGetParameters().
     * Do not convert the source start or source range to a primitive type.
     */
    private static boolean isValidGet(BigInteger ibaLength, int arrayLength, int offset, BigInteger start, int length) {

        if (arrayLength < 0 || offset < 0 || length < 0 || start == null || ibaLength == null) {
            return false;
        }

        if (start.signum() < 0) {
            return false;
        }

        if (offset > arrayLength) {
            return false;
        }

        if (length > arrayLength - offset) {
            return false;
        }

        if (start.compareTo(ibaLength) > 0) {
            return false;
        }

        return BigInteger.valueOf(length).compareTo(ibaLength.subtract(start)) <= 0;
    }

    private AssertionError failure(IbaFuzzInput input, String message, Throwable cause) {
        String fullMessage = spec.name() + ": " + message + " [" + input + "]";

        if (cause == null) {
            return new AssertionError(fullMessage);
        }

        return new AssertionError(fullMessage, cause);
    }
}
