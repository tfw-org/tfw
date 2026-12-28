package tfw.immutable.ibaf.byteibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.byteiba.ByteIba;

public final class ByteIbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<byte[], ByteIba> SPEC = new IbaFuzzSpec<>(
            "ByteIbaFactoryFromByteArray",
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
                public void initialize(byte[] array, FuzzedDataProvider data) {
                    for (int index = 0; index < array.length; index++) {
                        array[index] = randomValue(index, data);
                    }
                }

                private byte randomValue(int index, FuzzedDataProvider data) {
                    switch (index & 7) {
                        case 0:
                            return Byte.MIN_VALUE;
                        case 1:
                            return Byte.MAX_VALUE;
                        case 2:
                            return 0;
                        case 3:
                            return -1;
                        case 4:
                            return 1;
                        default:
                            return (byte) data.consumeInt();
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
            array -> ByteIbaFactoryFromByteArray.create(array).create(),
            ByteIba::length,
            ByteIba::get);

    private static final IbaFuzzHarness<byte[], ByteIba> HARNESS = new IbaFuzzHarness<>(SPEC);

    private ByteIbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
// AUTO GENERATED FROM TEMPLATE
