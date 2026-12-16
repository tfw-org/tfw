package tfw.immutable.ibaf.floatibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.floatiba.FloatIba;

public final class FloatIbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<float[], FloatIba> SPEC = new IbaFuzzSpec<>(
            "FloatIbaFactoryFromArray",
            new ArrayFuzzAdapter<>() {
                @Override
                public float[] create(int length) {
                    return new float[length];
                }

                @Override
                public int length(float[] array) {
                    return array.length;
                }

                @Override
                public void initialize(float[] array) {}

                @Override
                public float[] copy(float[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(
                        final float[] expected, int expectedIndex, float[] actual, int actualIndex) {}
            },
            array -> FloatIbaFactoryFromArray.create(array).create(),
            FloatIba::length,
            FloatIba::get);

    private static final IbaFuzzHarness<float[], FloatIba> HARNESS = new IbaFuzzHarness<>(SPEC);

    private FloatIbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
// AUTO GENERATED FROM TEMPLATE
