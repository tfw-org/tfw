// booleaniba,byteiba,chariba,doubleiba,floatiba,intiba,longiba,objectiba,shortiba
package ${PACKAGE};

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class ${NAME}IbaFrom${NAME}ArrayTest {
    @Test
    void validTest() throws Exception {
        final ${TYPE}[] source = new ${TYPE}[10];
        final ${TYPE}[] destination = new ${TYPE}[10];

        Arrays.fill(source, ${DEFAULT_VALUE_2});

        try (${NAME}Iba${TEMPLATE} iba = ${NAME}IbaFrom${NAME}Array.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.TEN);

            iba.get(destination, 0, BigInteger.ZERO, destination.length);

            assertThat(destination).isEqualTo(source);
        }
    }

    @Test
    void emptyArrayTest() throws Exception {
        final ${TYPE}[] source = new ${TYPE}[0];

        try (${NAME}Iba${TEMPLATE} iba = ${NAME}IbaFrom${NAME}Array.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.ZERO);
        }
    }

    @Test
    void closedTest() throws Exception {
        final ${TYPE}[] source = new ${TYPE}[1];
        final ${TYPE}[] destination = new ${TYPE}[1];
        final ${NAME}Iba${TEMPLATE} iba = ${NAME}IbaFrom${NAME}Array.create(source);

        iba.close();

        assertThatThrownBy(() -> iba.get(destination, 0, BigInteger.ZERO, 0))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");

        assertThatThrownBy(iba::length)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");
    }
}
