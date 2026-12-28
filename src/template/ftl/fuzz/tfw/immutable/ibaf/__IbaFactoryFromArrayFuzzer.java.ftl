// booleanibaf,byteibaf,charibaf,doubleibaf,floatibaf,intibaf,longibaf,objectibaf,shortibaf
package ${PACKAGE};

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import tfw.fuzz.ArrayFuzzAdapter;
import tfw.fuzz.IbaFuzzHarness;
import tfw.fuzz.IbaFuzzSpec;
import tfw.immutable.iba.${LOWER_NAME}iba.${NAME}Iba;

public final class ${NAME}IbaFactoryFromArrayFuzzer {
    private static final IbaFuzzSpec<${TYPE}[], ${NAME}Iba<#if TYPE == "Object"><Object></#if>> SPEC = new IbaFuzzSpec<>(
            "${NAME}IbaFactoryFrom${NAME}Array",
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
                public void initialize(${TYPE}[] array) {
${FUZZ_INITIALIZE}
                }

                @Override
                public void initialize(${TYPE}[] array, FuzzedDataProvider data) {
                    for (int index = 0; index < array.length; index++) {
                        array[index] = randomValue(index, data);
                    }
                }

                private ${TYPE} randomValue(int index, FuzzedDataProvider data) {
${IBAF_FUZZ_RANDOM_INITIALIZE}
                }

                @Override
                public ${TYPE}[] copy(${TYPE}[] array) {
                    return array.clone();
                }

                @Override
                public void assertElementEquals(<#if FUZZ_SINGLE_LINE_ASSERT_ELEMENT_EQUALS>${TYPE}[] expected, int expectedIndex, ${TYPE}[] actual, int actualIndex<#else>
                        ${TYPE}[] expected, int expectedIndex, ${TYPE}[] actual, int actualIndex</#if>) {
${FUZZ_ASSERT_ELEMENT_EQUALS}
                }
            },
            array -> ${NAME}IbaFactoryFrom${NAME}Array.<#if TYPE == "Object"><Object></#if>create(array).create(),
            ${NAME}Iba::length,
            ${NAME}Iba::get);

    private static final IbaFuzzHarness<${TYPE}[], ${NAME}Iba<#if TYPE == "Object"><Object></#if>> HARNESS = new IbaFuzzHarness<>(SPEC);

    private ${NAME}IbaFactoryFromArrayFuzzer() {}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) throws Exception {
        HARNESS.fuzz(data);
    }
}
