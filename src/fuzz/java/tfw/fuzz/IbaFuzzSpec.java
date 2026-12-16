package tfw.fuzz;

import java.io.IOException;
import java.math.BigInteger;
import tfw.immutable.iba.ImmutableBigIntegerArray;

public final class IbaFuzzSpec<A, I extends ImmutableBigIntegerArray> {
    @FunctionalInterface
    public interface CreateFunction<A, I> {
        I create(A array) throws IOException;
    }

    @FunctionalInterface
    public interface LengthFunction<I> {
        BigInteger length(I iba) throws IOException;
    }

    @FunctionalInterface
    public interface GetFunction<A, I> {
        void get(I iba, A destination, int offset, BigInteger start, int length) throws IOException;
    }

    private final String name;
    private final ArrayFuzzAdapter<A> adapter;
    private final CreateFunction<A, I> create;
    private final LengthFunction<I> length;
    private final GetFunction<A, I> get;

    public IbaFuzzSpec(
            String name,
            ArrayFuzzAdapter<A> adapter,
            CreateFunction<A, I> create,
            LengthFunction<I> length,
            GetFunction<A, I> get) {

        this.name = name;
        this.adapter = adapter;
        this.create = create;
        this.length = length;
        this.get = get;
    }

    public String name() {
        return name;
    }

    public ArrayFuzzAdapter<A> adapter() {
        return adapter;
    }

    public I create(A array) throws IOException {
        return create.create(array);
    }

    public BigInteger length(I iba) throws IOException {
        return length.length(iba);
    }

    public void get(I iba, A destination, int offset, BigInteger start, int length) throws IOException {
        get.get(iba, destination, offset, start, length);
    }
}
