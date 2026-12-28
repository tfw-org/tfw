package tfw.immutable.ibaf.booleanibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.booleaniba.BooleanIba;

public final class BooleanIbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<boolean[], BooleanIba> SPEC = new IbaFuzzSpec<>(
            "BooleanIbaFactoryFromBooleanArray",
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
                public void initialize(boolean[] array) {
                    for (int i = 0; i < array.length; i++) {
                        array[i] = (i & 1) != 0;
                    }
                }

                @Override
                public void initialize(boolean[] array, FuzzedDataProvider data) {
                    for (int index = 0; index < array.length; index++) {
                        array[index] = randomValue(index, data);
                    }
                }

                private boolean randomValue(int index, FuzzedDataProvider data) {
                    switch (index & 7) {
                        case 0:
                            return false;
                        case 1:
                            return true;
                        default:
                            return data.consumeBoolean();
                    }
                }

                @Override
                public boolean[] copy(boolean[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(
                        boolean[] expected, int expectedIndex, boolean[] actual, int actualIndex) {
                    if (expected[expectedIndex] != actual[actualIndex]) {
                        throw new AssertionError(
                                "expected=" + expected[expectedIndex] + ", actual=" + actual[actualIndex]);
                    }
                }
            },
            array -> BooleanIbaFactoryFromBooleanArray.create(array).create(),
            BooleanIba::length,
            BooleanIba::get);

    private static final IbaFuzzHarness<boolean[], BooleanIba> HARNESS = new IbaFuzzHarness<>(SPEC);

    private BooleanIbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
// AUTO GENERATED FROM TEMPLATE
