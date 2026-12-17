package tfw.immutable.ibaf.bitibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.BitIbaFuzzHarness;

public final class BitIbaFactoryFromLongIbaFactoryFuzzer {
    private static final BitIbaFuzzHarness HARNESS = new BitIbaFuzzHarness("BitIbaFactoryFromLongIbaFactory");

    private BitIbaFactoryFromLongIbaFactoryFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
