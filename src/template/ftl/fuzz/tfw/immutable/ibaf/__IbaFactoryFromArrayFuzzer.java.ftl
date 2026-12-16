// booleanibaf,byteibaf,charibaf,doubleibaf,floatibaf,intibaf,longibaf,objectibaf,shortibaf
package ${PACKAGE};

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.${LOWER_NAME}iba.${NAME}Iba;

public final class ${NAME}IbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<${TYPE}[], ${NAME}Iba<#if TYPE == "Object"><Object></#if>> SPEC = new IbaFuzzSpec<>(
            "${NAME}IbaFactoryFromArray",
            new ArrayFuzzAdapter<>() {
                @Override
                public ${TYPE}[] create(int length) {
                    return new ${TYPE}[length];
                }

                @Override
                public int length(${TYPE}[] array) {
                    return array.length;
                }

                @Override
                public void initialize(${TYPE}[] array) {}

                @Override
                public ${TYPE}[] copy(${TYPE}[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(<#if FUZZ_SINGLE_LINE_ASSERT_ELEMENT_EQUALS>final ${TYPE}[] expected, int expectedIndex, ${TYPE}[] actual, int actualIndex<#else>
                        final ${TYPE}[] expected, int expectedIndex, ${TYPE}[] actual, int actualIndex</#if>) {}
            },
            array -> ${NAME}IbaFactoryFromArray.<#if TYPE == "Object"><Object></#if>create(array).create(),
            ${NAME}Iba::length,
            ${NAME}Iba::get);

    private static final IbaFuzzHarness<${TYPE}[], ${NAME}Iba<#if TYPE == "Object"><Object></#if>> HARNESS = new IbaFuzzHarness<>(SPEC);

    private ${NAME}IbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
