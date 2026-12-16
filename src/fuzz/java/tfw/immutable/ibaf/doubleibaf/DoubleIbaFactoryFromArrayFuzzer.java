package tfw.immutable.ibaf.doubleibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.doubleiba.DoubleIba;

public final class DoubleIbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<double[], DoubleIba> SPEC = new IbaFuzzSpec<>(
            "DoubleIbaFactoryFromArray",
            new ArrayFuzzAdapter<>() {
                @Override
                public double[] create(int length) {
                    return new double[length];
                }

                @Override
                public int length(double[] array) {
                    return array.length;
                }

                @Override
                public void initialize(double[] array) {}

                @Override
                public double[] copy(double[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(
                        final double[] expected, int expectedIndex, double[] actual, int actualIndex) {}
            },
            array -> DoubleIbaFactoryFromArray.create(array).create(),
            DoubleIba::length,
            DoubleIba::get);

    private static final IbaFuzzHarness<double[], DoubleIba> HARNESS = new IbaFuzzHarness<>(SPEC);

    private DoubleIbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
// AUTO GENERATED FROM TEMPLATE
