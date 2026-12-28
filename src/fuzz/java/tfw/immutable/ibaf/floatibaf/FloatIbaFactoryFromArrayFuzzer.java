package tfw.immutable.ibaf.floatibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.floatiba.FloatIba;

public final class FloatIbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<float[], FloatIba> SPEC = new IbaFuzzSpec<>(
            "FloatIbaFactoryFromFloatArray",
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
                public void initialize(float[] array) {
                    for (int i = 0; i < array.length; i++) {
                        switch (i & 7) {
                            case 0:
                                array[i] = 0.0f;
                                break;
                            case 1:
                                array[i] = -0.0f;
                                break;
                            case 2:
                                array[i] = Float.NaN;
                                break;
                            case 3:
                                array[i] = Float.POSITIVE_INFINITY;
                                break;
                            case 4:
                                array[i] = Float.NEGATIVE_INFINITY;
                                break;
                            case 5:
                                array[i] = Float.MIN_VALUE;
                                break;
                            case 6:
                                array[i] = Float.MAX_VALUE;
                                break;
                            default:
                                array[i] = i * 1.2345678f;
                                break;
                        }
                    }
                }

                @Override
                public void initialize(float[] array, FuzzedDataProvider data) {
                    for (int index = 0; index < array.length; index++) {
                        array[index] = randomValue(index, data);
                    }
                }

                private float randomValue(int index, FuzzedDataProvider data) {
                    switch (index & 7) {
                        case 0:
                            return 0.0f;
                        case 1:
                            return -0.0f;
                        case 2:
                            return Float.NaN;
                        case 3:
                            return Float.POSITIVE_INFINITY;
                        case 4:
                            return Float.NEGATIVE_INFINITY;
                        case 5:
                            return Float.MIN_VALUE;
                        case 6:
                            return Float.MAX_VALUE;
                        default:
                            return data.consumeFloat();
                    }
                }

                @Override
                public float[] copy(float[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(float[] expected, int expectedIndex, float[] actual, int actualIndex) {
                    int expectedBits = Float.floatToRawIntBits(expected[expectedIndex]);
                    int actualBits = Float.floatToRawIntBits(actual[actualIndex]);
                    if (expectedBits != actualBits) {
                        throw new AssertionError("expectedBits="
                                + Integer.toHexString(expectedBits)
                                + ", actualBits=" + Integer.toHexString(actualBits));
                    }
                }
            },
            array -> FloatIbaFactoryFromFloatArray.create(array).create(),
            FloatIba::length,
            FloatIba::get);

    private static final IbaFuzzHarness<float[], FloatIba> HARNESS = new IbaFuzzHarness<>(SPEC);

    private FloatIbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
// AUTO GENERATED FROM TEMPLATE
