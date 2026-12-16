package tfw.immutable.ibaf.byteibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.byteiba.ByteIba;

public final class ByteIbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<byte[], ByteIba> SPEC = new IbaFuzzSpec<>(
            "ByteIbaFactoryFromArray",
            new ArrayFuzzAdapter<>() {
                @Override
                public byte[] create(int length) {
                    return new byte[length];
                }

                @Override
                public int length(byte[] array) {
                    return array.length;
                }

                @Override
                public void initialize(byte[] array) {
                    for (int i = 0; i < array.length; i++) {
                        array[i] = (byte) (i * 37 + 11);
                    }
                }

                @Override
                public byte[] copy(byte[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(byte[] expected, int expectedIndex, byte[] actual, int actualIndex) {
                    if (expected[expectedIndex] != actual[actualIndex]) {
                        throw new AssertionError(
                                "expected=" + expected[expectedIndex] + ", actual=" + actual[actualIndex]);
                    }
                }
            },
            array -> ByteIbaFactoryFromArray.create(array).create(),
            ByteIba::length,
            ByteIba::get);

    private static final IbaFuzzHarness<byte[], ByteIba> HARNESS = new IbaFuzzHarness<>(SPEC);

    private ByteIbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
// AUTO GENERATED FROM TEMPLATE
