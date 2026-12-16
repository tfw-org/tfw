package tfw.immutable.ibaf.intibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.intiba.IntIba;

public final class IntIbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<int[], IntIba> SPEC = new IbaFuzzSpec<>(
            "IntIbaFactoryFromArray",
            new ArrayFuzzAdapter<>() {
                @Override
                public int[] create(int length) {
                    return new int[length];
                }

                @Override
                public int length(int[] array) {
                    return array.length;
                }

                @Override
                public void initialize(int[] array) {}

                @Override
                public int[] copy(int[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(
                        final int[] expected, int expectedIndex, int[] actual, int actualIndex) {}
            },
            array -> IntIbaFactoryFromArray.create(array).create(),
            IntIba::length,
            IntIba::get);

    private static final IbaFuzzHarness<int[], IntIba> HARNESS = new IbaFuzzHarness<>(SPEC);

    private IntIbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
// AUTO GENERATED FROM TEMPLATE
