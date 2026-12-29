package tfw.immutable.ibaf.bitibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.BitIbaFuzzHarness;
import tfw.immutable.ibaf.longibaf.LongIbaFactoryFromLongArray;

public final class BitIbaFactoryFromLongIbaFactoryFuzzer {
    private static final BitIbaFuzzHarness HARNESS = new BitIbaFuzzHarness(
            "BitIbaFactoryFromLongIbaFactory",
            (source, input) -> BitIbaFactoryFromLongIbaFactory.create(
                    LongIbaFactoryFromLongArray.create(source), input.firstLongOffsetInBits(), input.bitLength()));

    private BitIbaFactoryFromLongIbaFactoryFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
