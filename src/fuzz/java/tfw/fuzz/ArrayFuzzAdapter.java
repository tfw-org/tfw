package tfw.fuzz;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;

public interface ArrayFuzzAdapter<A> {

    A create(int length);

    int length(A array);

    void initialize(A array);

    default void initialize(A array, FuzzedDataProvider data) {
        initialize(array);
    }

    A copy(A array);

    void assertElementEquals(A expected, int expectedIndex, A actual, int actualIndex);
}
