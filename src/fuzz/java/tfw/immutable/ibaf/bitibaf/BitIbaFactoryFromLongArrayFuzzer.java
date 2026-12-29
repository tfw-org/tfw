package tfw.immutable.ibaf.bitibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.BitIbaFuzzHarness;

public final class BitIbaFactoryFromLongArrayFuzzer {
    private static final BitIbaFuzzHarness HARNESS = new BitIbaFuzzHarness(
            "BitIbaFactoryFromLongArray",
            (source, input) ->
                    BitIbaFactoryFromLongArray.create(source, input.firstLongOffsetInBits(), input.bitLength()));

    private BitIbaFactoryFromLongArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
