// booleanibaf,byteibaf,charibaf,doubleibaf,floatibaf,intibaf,longibaf,objectibaf,shortibaf
package ${PACKAGE};

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.iba.${LOWER_NAME}iba.${NAME}Iba;

final class ${NAME}IbaFactoryFrom${NAME}ArrayTest {
    @Test
    void createTest() throws Exception {
        final ${TYPE}[] expected = {${DEFAULT_VALUE}, ${DEFAULT_VALUE_2}, ${DEFAULT_VALUE}};
        final ${TYPE}[] actual = new ${TYPE}[expected.length];

        final ${NAME}IbaFactory${TEMPLATE} factory = ${NAME}IbaFactoryFrom${NAME}Array.create(expected);

        final ${NAME}Iba${TEMPLATE} first = factory.create();

        try (${NAME}Iba${TEMPLATE} second = factory.create()) {
            assertThat(first).isNotSameAs(second);
            assertThat(first.length()).isEqualTo(BigInteger.valueOf(expected.length));

            first.get(actual, 0, BigInteger.ZERO, actual.length);

            assertThat(actual).isEqualTo(expected);

            first.close();

            // Closing one instance must not affect another instance.
            assertThat(second.length()).isEqualTo(BigInteger.valueOf(expected.length));

            second.get(actual, 0, BigInteger.ZERO, actual.length);

            assertThat(actual).isEqualTo(expected);
        }
    }

    @Test
    void nullArrayTest() {
        final ${NAME}IbaFactory${TEMPLATE} factory = ${NAME}IbaFactoryFrom${NAME}Array.create(null);

        assertThatThrownBy(factory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array == null not allowed!");
    }
}
