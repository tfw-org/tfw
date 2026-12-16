package tfw.immutable.ibaf.booleanibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.booleaniba.BooleanIba;

public final class BooleanIbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<boolean[], BooleanIba> SPEC = new IbaFuzzSpec<>(
            "BooleanIbaFactoryFromArray",
            new ArrayFuzzAdapter<>() {
                @Override
                public boolean[] create(int length) {
                    return new boolean[length];
                }

                @Override
                public int length(boolean[] array) {
                    return array.length;
                }

                @Override
                public void initialize(boolean[] array) {}

                @Override
                public boolean[] copy(boolean[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(
                        final boolean[] expected, int expectedIndex, boolean[] actual, int actualIndex) {}
            },
            array -> BooleanIbaFactoryFromArray.create(array).create(),
            BooleanIba::length,
            BooleanIba::get);

    private static final IbaFuzzHarness<boolean[], BooleanIba> HARNESS = new IbaFuzzHarness<>(SPEC);

    private BooleanIbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
// AUTO GENERATED FROM TEMPLATE
