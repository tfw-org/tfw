package tfw.immutable.ibaf.doubleibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.doubleiba.DoubleIba;

public final class DoubleIbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<double[], DoubleIba> SPEC = new IbaFuzzSpec<>(
            "DoubleIbaFactoryFromDoubleArray",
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
                public void initialize(double[] array) {
                    for (int i = 0; i < array.length; i++) {
                        switch (i & 7) {
                            case 0:
                                array[i] = 0.0;
                                break;
                            case 1:
                                array[i] = -0.0;
                                break;
                            case 2:
                                array[i] = Double.NaN;
                                break;
                            case 3:
                                array[i] = Double.POSITIVE_INFINITY;
                                break;
                            case 4:
                                array[i] = Double.NEGATIVE_INFINITY;
                                break;
                            case 5:
                                array[i] = Double.MIN_VALUE;
                                break;
                            case 6:
                                array[i] = Double.MAX_VALUE;
                                break;
                            default:
                                array[i] = i * 1.23456789;
                                break;
                        }
                    }
                }

                @Override
                public void initialize(double[] array, FuzzedDataProvider data) {
                    for (int index = 0; index < array.length; index++) {
                        array[index] = randomValue(index, data);
                    }
                }

                private double randomValue(int index, FuzzedDataProvider data) {
                    switch (index & 7) {
                        case 0:
                            return 0.0;
                        case 1:
                            return -0.0;
                        case 2:
                            return Double.NaN;
                        case 3:
                            return Double.POSITIVE_INFINITY;
                        case 4:
                            return Double.NEGATIVE_INFINITY;
                        case 5:
                            return Double.MIN_VALUE;
                        case 6:
                            return Double.MAX_VALUE;
                        default:
                            return data.consumeDouble();
                    }
                }

                @Override
                public double[] copy(double[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(
                        double[] expected, int expectedIndex, double[] actual, int actualIndex) {
                    long expectedBits = Double.doubleToRawLongBits(expected[expectedIndex]);
                    long actualBits = Double.doubleToRawLongBits(actual[actualIndex]);
                    if (expectedBits != actualBits) {
                        throw new AssertionError("expectedBits="
                                + Long.toHexString(expectedBits)
                                + ", actualBits=" + Long.toHexString(actualBits));
                    }
                }
            },
            array -> DoubleIbaFactoryFromDoubleArray.create(array).create(),
            DoubleIba::length,
            DoubleIba::get);

    private static final IbaFuzzHarness<double[], DoubleIba> HARNESS = new IbaFuzzHarness<>(SPEC);

    private DoubleIbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
// AUTO GENERATED FROM TEMPLATE
