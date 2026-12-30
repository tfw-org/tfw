package tfw.immutable.ibaf.bitibaf;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.BitIbaFuzzHarness;
import tfw.immutable.ilaf.longilaf.LongIlaFactoryFromArray;

public final class BitIbaFactoryFromLongIlaFactoryFuzzer {
    private static final BitIbaFuzzHarness HARNESS = new BitIbaFuzzHarness(
            "BitIbaFactoryFromLongIlaFactory",
            (source, input) -> BitIbaFactoryFromLongIlaFactory.create(
                    LongIlaFactoryFromArray.create(source), input.firstLongOffsetInBits(), input.bitLength()));

    private BitIbaFactoryFromLongIlaFactoryFuzzer() {
        // non-instantiable class
    }

    public static void fuzzerTestOneInput(final FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
