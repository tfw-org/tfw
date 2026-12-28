// booleaniba,byteiba,chariba,doubleiba,floatiba,intiba,longiba,objectiba,shortiba
package ${PACKAGE};

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import tfw.immutable.ila.${LOWERCASE}ila.${NAME}Ila;
import tfw.immutable.ila.${LOWERCASE}ila.${NAME}IlaFromArray;

final class ${NAME}IbaFrom${NAME}IlaTest {
    @Test
    void argumentsTest() {
        assertThatThrownBy(() -> ${NAME}IbaFrom${NAME}Ila.create(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ila (=null) == null not allowed!");
    }

    @Test
    void readTest() throws IOException {
        final ${TYPE}[] source = new ${TYPE}[4];
        final ${TYPE}[] destination = new ${TYPE}[4];
        final ${TYPE}[] expected = new ${TYPE}[4];

        Arrays.fill(source, ${DEFAULT_VALUE_2});
        Arrays.fill(destination, ${DEFAULT_VALUE});
        Arrays.fill(expected, ${DEFAULT_VALUE});
        Arrays.fill(expected, 1, 3, ${DEFAULT_VALUE_2});

        final ${NAME}Ila${TEMPLATE} ila = ${NAME}IlaFromArray.create(source);

        try (${NAME}Iba${TEMPLATE} iba = ${NAME}IbaFrom${NAME}Ila.create(ila)) {
            assertThat(iba.length()).isEqualTo(BigInteger.valueOf(source.length));

            iba.get(destination, 1, BigInteger.ONE, 2);

            assertThat(destination).isEqualTo(expected);
        }
    }

    @Test
    void boundaryTest() throws IOException {
        final ${TYPE}[] source = new ${TYPE}[3];
        final ${TYPE}[] destination = new ${TYPE}[3];
        final BigInteger invalidArrayOffsetLength = BigInteger.valueOf(3);
        final BigInteger invalidIbaStartLength = BigInteger.valueOf(4);

        try (${NAME}Iba${TEMPLATE} iba = ${NAME}IbaFrom${NAME}Ila.create(${NAME}IlaFromArray.create(source))) {
            iba.get(destination, destination.length, BigInteger.valueOf(3), 0);
            iba.get(destination, 0, BigInteger.valueOf(3), 0);

            assertThat(destination).isEqualTo(source);

            assertThatThrownBy(() -> iba.get(destination, destination.length + 1, invalidArrayOffsetLength, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("length (=0) > arrayLength-arrayOffset (=-1) not allowed!");

            assertThatThrownBy(() -> iba.get(destination, 0, invalidIbaStartLength, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("length (=0) > ibaLength-ibaStart (=-1) not allowed!");
        }
    }

    @Test
    void closeTest() throws IOException {
        final ${NAME}Ila${TEMPLATE} ila = ${NAME}IlaFromArray.create(new ${TYPE}[1]);

        final ${NAME}Iba${TEMPLATE} iba = ${NAME}IbaFrom${NAME}Ila.create(ila);

        iba.close();

        assertThatThrownBy(ila::length)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");

        assertThatThrownBy(iba::length)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");

        iba.close();
    }
}
