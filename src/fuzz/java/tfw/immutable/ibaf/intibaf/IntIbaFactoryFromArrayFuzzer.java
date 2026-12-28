package tfw.immutable.ibaf.intibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.intiba.IntIba;

public final class IntIbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<int[], IntIba> SPEC = new IbaFuzzSpec<>(
            "IntIbaFactoryFromIntArray",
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
                public void initialize(int[] array) {
                    for (int i = 0; i < array.length; i++) {
                        array[i] = i * 0x9e3779b9 ^ 0x12345678;
                    }
                }

                @Override
                public void initialize(int[] array, FuzzedDataProvider data) {
                    for (int index = 0; index < array.length; index++) {
                        array[index] = randomValue(index, data);
                    }
                }

                private int randomValue(int index, FuzzedDataProvider data) {
                    switch (index & 7) {
                        case 0:
                            return Integer.MIN_VALUE;
                        case 1:
                            return Integer.MAX_VALUE;
                        case 2:
                            return 0;
                        case 3:
                            return -1;
                        case 4:
                            return 1;
                        default:
                            return data.consumeInt();
                    }
                }

                @Override
                public int[] copy(int[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(int[] expected, int expectedIndex, int[] actual, int actualIndex) {
                    if (expected[expectedIndex] != actual[actualIndex]) {
                        throw new AssertionError(
                                "expected=" + expected[expectedIndex] + ", actual=" + actual[actualIndex]);
                    }
                }
            },
            array -> IntIbaFactoryFromIntArray.create(array).create(),
            IntIba::length,
            IntIba::get);

    private static final IbaFuzzHarness<int[], IntIba> HARNESS = new IbaFuzzHarness<>(SPEC);

    private IntIbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
// AUTO GENERATED FROM TEMPLATE
