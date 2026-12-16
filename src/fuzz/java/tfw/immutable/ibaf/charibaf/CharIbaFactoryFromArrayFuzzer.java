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
                public void initialize(char[] array) {}

                @Override
                public char[] copy(char[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(
                        final char[] expected, int expectedIndex, char[] actual, int actualIndex) {}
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
