package tfw.fuzz;

public interface ArrayFuzzAdapter<A> {

    A create(int length);

    int length(A array);

    void initialize(A array);

    A copy(A array);

    void assertElementEquals(A expected, int expectedIndex, A actual, int actualIndex);
}
