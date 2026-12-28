package tfw.immutable.iba.intiba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import tfw.immutable.ila.intila.IntIla;
import tfw.immutable.ila.intila.IntIlaFromArray;

final class IntIbaFromIntIlaTest {
    @Test
    void argumentsTest() {
        assertThatThrownBy(() -> IntIbaFromIntIla.create(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ila (=null) == null not allowed!");
    }

    @Test
    void readTest() throws IOException {
        final int[] source = new int[4];
        final int[] destination = new int[4];
        final int[] expected = new int[4];

        Arrays.fill(source, 1);
        Arrays.fill(destination, 0);
        Arrays.fill(expected, 0);
        Arrays.fill(expected, 1, 3, 1);

        final IntIla ila = IntIlaFromArray.create(source);

        try (IntIba iba = IntIbaFromIntIla.create(ila)) {
            assertThat(iba.length()).isEqualTo(BigInteger.valueOf(source.length));

            iba.get(destination, 1, BigInteger.ONE, 2);

            assertThat(destination).isEqualTo(expected);
        }
    }

    @Test
    void boundaryTest() throws IOException {
        final int[] source = new int[3];
        final int[] destination = new int[3];
        final BigInteger invalidArrayOffsetLength = BigInteger.valueOf(3);
        final BigInteger invalidIbaStartLength = BigInteger.valueOf(4);

        try (IntIba iba = IntIbaFromIntIla.create(IntIlaFromArray.create(source))) {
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
        final IntIla ila = IntIlaFromArray.create(new int[1]);

        final IntIba iba = IntIbaFromIntIla.create(ila);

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
// AUTO GENERATED FROM TEMPLATE
