package tfw.immutable;

/**
 * Defines the common limits for immutable bit-oriented data structures.
 */
public interface Bit {
    /**
     * The maximum number of bits supported in a Java {@code long[]} array.
     *
     * <p>This limit is based on a conservative maximum Java array length
     * of {@code Integer.MAX_VALUE - 8} elements. It also limits the length
     * of an individual bit operation.
     */
    long MAX_BITS_IN_ARRAY = (Integer.MAX_VALUE - 8) * (long) Long.SIZE;
}
