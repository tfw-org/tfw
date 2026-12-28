package tfw.immutable.iba.objectiba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import tfw.immutable.ila.objectila.ObjectIla;
import tfw.immutable.ila.objectila.ObjectIlaFromArray;

final class ObjectIbaFromObjectIlaTest {
    @Test
    void argumentsTest() {
        assertThatThrownBy(() -> ObjectIbaFromObjectIla.create(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ila (=null) == null not allowed!");
    }

    @Test
    void readTest() throws IOException {
        final Object[] source = new Object[4];
        final Object[] destination = new Object[4];
        final Object[] expected = new Object[4];

        Arrays.fill(source, String.class);
        Arrays.fill(destination, Object.class);
        Arrays.fill(expected, Object.class);
        Arrays.fill(expected, 1, 3, String.class);

        final ObjectIla<Object> ila = ObjectIlaFromArray.create(source);

        try (ObjectIba<Object> iba = ObjectIbaFromObjectIla.create(ila)) {
            assertThat(iba.length()).isEqualTo(BigInteger.valueOf(source.length));

            iba.get(destination, 1, BigInteger.ONE, 2);

            assertThat(destination).isEqualTo(expected);
        }
    }

    @Test
    void boundaryTest() throws IOException {
        final Object[] source = new Object[3];
        final Object[] destination = new Object[3];
        final BigInteger invalidArrayOffsetLength = BigInteger.valueOf(3);
        final BigInteger invalidIbaStartLength = BigInteger.valueOf(4);

        try (ObjectIba<Object> iba = ObjectIbaFromObjectIla.create(ObjectIlaFromArray.create(source))) {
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
        final ObjectIla<Object> ila = ObjectIlaFromArray.create(new Object[1]);

        final ObjectIba<Object> iba = ObjectIbaFromObjectIla.create(ila);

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
