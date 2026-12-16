package tfw.immutable.ibaf.objectibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.objectiba.ObjectIba;

public final class ObjectIbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<Object[], ObjectIba<Object>> SPEC = new IbaFuzzSpec<>(
            "ObjectIbaFactoryFromArray",
            new ArrayFuzzAdapter<>() {
                @Override
                public Object[] create(int length) {
                    return new Object[length];
                }

                @Override
                public int length(Object[] array) {
                    return array.length;
                }

                @Override
                public void initialize(Object[] array) {
                    for (int i = 0; i < array.length; i++) {
                        switch (i & 3) {
                            case 0:
                                array[i] = null;
                                break;
                            case 1:
                                array[i] = "tfw-" + i;
                                break;
                            case 2:
                                array[i] = Integer.valueOf(i);
                                break;
                            default:
                                array[i] = Long.valueOf(i);
                                break;
                        }
                    }
                }

                @Override
                public Object[] copy(Object[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(
                        Object[] expected, int expectedIndex, Object[] actual, int actualIndex) {
                    Object expectedValue = expected[expectedIndex];
                    Object actualValue = actual[actualIndex];
                    if (expectedValue == null ? actualValue != null : !expectedValue.equals(actualValue)) {
                        throw new AssertionError("expected=" + expectedValue + ", actual=" + actualValue);
                    }
                }
            },
            array -> ObjectIbaFactoryFromArray.<Object>create(array).create(),
            ObjectIba::length,
            ObjectIba::get);

    private static final IbaFuzzHarness<Object[], ObjectIba<Object>> HARNESS = new IbaFuzzHarness<>(SPEC);

    private ObjectIbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
// AUTO GENERATED FROM TEMPLATE
