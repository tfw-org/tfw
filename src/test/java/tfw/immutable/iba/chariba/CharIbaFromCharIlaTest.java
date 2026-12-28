package tfw.immutable.iba.chariba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import tfw.immutable.ila.charila.CharIla;
import tfw.immutable.ila.charila.CharIlaFromArray;

final class CharIbaFromCharIlaTest {
    @Test
    void argumentsTest() {
        assertThatThrownBy(() -> CharIbaFromCharIla.create(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ila (=null) == null not allowed!");
    }

    @Test
    void readTest() throws IOException {
        final char[] source = new char[4];
        final char[] destination = new char[4];
        final char[] expected = new char[4];

        Arrays.fill(source, (char) 1);
        Arrays.fill(destination, (char) 0);
        Arrays.fill(expected, (char) 0);
        Arrays.fill(expected, 1, 3, (char) 1);

        final CharIla ila = CharIlaFromArray.create(source);

        try (CharIba iba = CharIbaFromCharIla.create(ila)) {
            assertThat(iba.length()).isEqualTo(BigInteger.valueOf(source.length));

            iba.get(destination, 1, BigInteger.ONE, 2);

            assertThat(destination).isEqualTo(expected);
        }
    }

    @Test
    void boundaryTest() throws IOException {
        final char[] source = new char[3];
        final char[] destination = new char[3];
        final BigInteger invalidArrayOffsetLength = BigInteger.valueOf(3);
        final BigInteger invalidIbaStartLength = BigInteger.valueOf(4);

        try (CharIba iba = CharIbaFromCharIla.create(CharIlaFromArray.create(source))) {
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
        final CharIla ila = CharIlaFromArray.create(new char[1]);

        final CharIba iba = CharIbaFromCharIla.create(ila);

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
