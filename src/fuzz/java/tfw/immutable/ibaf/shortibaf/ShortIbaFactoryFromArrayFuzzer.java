package tfw.immutable.ibaf.shortibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.shortiba.ShortIba;

public final class ShortIbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<short[], ShortIba> SPEC = new IbaFuzzSpec<>(
            "ShortIbaFactoryFromArray",
            new ArrayFuzzAdapter<>() {
                @Override
                public short[] create(int length) {
                    return new short[length];
                }

                @Override
                public int length(short[] array) {
                    return array.length;
                }

                @Override
                public void initialize(short[] array) {
                    for (int i = 0; i < array.length; i++) {
                        array[i] = (short) (i * 7919 + 12345);
                    }
                }

                @Override
                public short[] copy(short[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(short[] expected, int expectedIndex, short[] actual, int actualIndex) {
                    if (expected[expectedIndex] != actual[actualIndex]) {
                        throw new AssertionError(
                                "expected=" + expected[expectedIndex] + ", actual=" + actual[actualIndex]);
                    }
                }
            },
            array -> ShortIbaFactoryFromArray.create(array).create(),
            ShortIba::length,
            ShortIba::get);

    private static final IbaFuzzHarness<short[], ShortIba> HARNESS = new IbaFuzzHarness<>(SPEC);

    private ShortIbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
// AUTO GENERATED FROM TEMPLATE
