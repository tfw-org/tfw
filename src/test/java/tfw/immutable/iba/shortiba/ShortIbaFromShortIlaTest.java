package tfw.immutable.iba.shortiba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import tfw.immutable.ila.shortila.ShortIla;
import tfw.immutable.ila.shortila.ShortIlaFromArray;

final class ShortIbaFromShortIlaTest {
    @Test
    void argumentsTest() {
        assertThatThrownBy(() -> ShortIbaFromShortIla.create(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ila (=null) == null not allowed!");
    }

    @Test
    void readTest() throws IOException {
        final short[] source = new short[4];
        final short[] destination = new short[4];
        final short[] expected = new short[4];

        Arrays.fill(source, (short) 1);
        Arrays.fill(destination, (short) 0);
        Arrays.fill(expected, (short) 0);
        Arrays.fill(expected, 1, 3, (short) 1);

        final ShortIla ila = ShortIlaFromArray.create(source);

        try (ShortIba iba = ShortIbaFromShortIla.create(ila)) {
            assertThat(iba.length()).isEqualTo(BigInteger.valueOf(source.length));

            iba.get(destination, 1, BigInteger.ONE, 2);

            assertThat(destination).isEqualTo(expected);
        }
    }

    @Test
    void boundaryTest() throws IOException {
        final short[] source = new short[3];
        final short[] destination = new short[3];
        final BigInteger invalidArrayOffsetLength = BigInteger.valueOf(3);
        final BigInteger invalidIbaStartLength = BigInteger.valueOf(4);

        try (ShortIba iba = ShortIbaFromShortIla.create(ShortIlaFromArray.create(source))) {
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
        final ShortIla ila = ShortIlaFromArray.create(new short[1]);

        final ShortIba iba = ShortIbaFromShortIla.create(ila);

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
