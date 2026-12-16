package tfw.immutable.ibaf.charibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.chariba.CharIba;

public final class CharIbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<char[], CharIba> SPEC = new IbaFuzzSpec<>(
            "CharIbaFactoryFromArray",
            new ArrayFuzzAdapter<>() {
                @Override
                public char[] create(int length) {
                    return new char[length];
                }

                @Override
                public int length(char[] array) {
                    return array.length;
                }

                @Override
                public void initialize(char[] array) {
                    for (int i = 0; i < array.length; i++) {
                        switch (i & 3) {
                            case 0:
                                array[i] = '\0';
                                break;
                            case 1:
                                array[i] = '\uffff';
                                break;
                            case 2:
                                array[i] = (char) i;
                                break;
                            default:
                                array[i] = (char) (0xffff - i);
                                break;
                        }
                    }
                }

                @Override
                public char[] copy(char[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(char[] expected, int expectedIndex, char[] actual, int actualIndex) {
                    if (expected[expectedIndex] != actual[actualIndex]) {
                        throw new AssertionError(
                                "expected=" + (int) expected[expectedIndex] + ", actual=" + (int) actual[actualIndex]);
                    }
                }
            },
            array -> CharIbaFactoryFromArray.create(array).create(),
            CharIba::length,
            CharIba::get);

    private static final IbaFuzzHarness<char[], CharIba> HARNESS = new IbaFuzzHarness<>(SPEC);

    private CharIbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
// AUTO GENERATED FROM TEMPLATE
