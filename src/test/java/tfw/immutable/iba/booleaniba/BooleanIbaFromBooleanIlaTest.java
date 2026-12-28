package tfw.immutable.iba.booleaniba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import tfw.immutable.ila.booleanila.BooleanIla;
import tfw.immutable.ila.booleanila.BooleanIlaFromArray;

final class BooleanIbaFromBooleanIlaTest {
    @Test
    void argumentsTest() {
        assertThatThrownBy(() -> BooleanIbaFromBooleanIla.create(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ila (=null) == null not allowed!");
    }

    @Test
    void readTest() throws IOException {
        final boolean[] source = new boolean[4];
        final boolean[] destination = new boolean[4];
        final boolean[] expected = new boolean[4];

        Arrays.fill(source, true);
        Arrays.fill(destination, false);
        Arrays.fill(expected, false);
        Arrays.fill(expected, 1, 3, true);

        final BooleanIla ila = BooleanIlaFromArray.create(source);

        try (BooleanIba iba = BooleanIbaFromBooleanIla.create(ila)) {
            assertThat(iba.length()).isEqualTo(BigInteger.valueOf(source.length));

            iba.get(destination, 1, BigInteger.ONE, 2);

            assertThat(destination).isEqualTo(expected);
        }
    }

    @Test
    void boundaryTest() throws IOException {
        final boolean[] source = new boolean[3];
        final boolean[] destination = new boolean[3];
        final BigInteger invalidArrayOffsetLength = BigInteger.valueOf(3);
        final BigInteger invalidIbaStartLength = BigInteger.valueOf(4);

        try (BooleanIba iba = BooleanIbaFromBooleanIla.create(BooleanIlaFromArray.create(source))) {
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
        final BooleanIla ila = BooleanIlaFromArray.create(new boolean[1]);

        final BooleanIba iba = BooleanIbaFromBooleanIla.create(ila);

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
