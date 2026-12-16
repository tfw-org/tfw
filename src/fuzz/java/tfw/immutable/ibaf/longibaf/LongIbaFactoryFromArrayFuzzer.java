package tfw.immutable.ibaf.longibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.longiba.LongIba;

public final class LongIbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<long[], LongIba> SPEC = new IbaFuzzSpec<>(
            "LongIbaFactoryFromArray",
            new ArrayFuzzAdapter<>() {
                @Override
                public long[] create(int length) {
                    return new long[length];
                }

                @Override
                public int length(long[] array) {
                    return array.length;
                }

                @Override
                public void initialize(long[] array) {
                    for (int i = 0; i < array.length; i++) {
                        array[i] = 0x123456789ABCDEFL ^ ((long) i * 0x100000001L);
                    }
                }

                @Override
                public long[] copy(long[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(long[] expected, int expectedIndex, long[] actual, int actualIndex) {
                    if (expected[expectedIndex] != actual[actualIndex]) {
                        throw new AssertionError(
                                "expected=" + expected[expectedIndex] + ", actual=" + actual[actualIndex]);
                    }
                }
            },
            array -> LongIbaFactoryFromArray.create(array).create(),
            LongIba::length,
            LongIba::get);

    private static final IbaFuzzHarness<long[], LongIba> HARNESS = new IbaFuzzHarness<>(SPEC);

    private LongIbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
// AUTO GENERATED FROM TEMPLATE
