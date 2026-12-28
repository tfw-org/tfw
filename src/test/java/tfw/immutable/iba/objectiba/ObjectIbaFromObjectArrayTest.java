package tfw.immutable.iba.objectiba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class ObjectIbaFromObjectArrayTest {
    @Test
    void validTest() throws Exception {
        final Object[] source = new Object[10];
        final Object[] destination = new Object[10];

        Arrays.fill(source, String.class);

        try (ObjectIba<Object> iba = ObjectIbaFromObjectArray.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.TEN);

            iba.get(destination, 0, BigInteger.ZERO, destination.length);

            assertThat(destination).isEqualTo(source);
        }
    }

    @Test
    void emptyArrayTest() throws Exception {
        final Object[] source = new Object[0];

        try (ObjectIba<Object> iba = ObjectIbaFromObjectArray.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.ZERO);
        }
    }

    @Test
    void closedTest() throws Exception {
        final Object[] source = new Object[1];
        final Object[] destination = new Object[1];
        final ObjectIba<Object> iba = ObjectIbaFromObjectArray.create(source);

        iba.close();

        assertThatThrownBy(() -> iba.get(destination, 0, BigInteger.ZERO, 0))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");

        assertThatThrownBy(iba::length)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");
    }
}
// AUTO GENERATED FROM TEMPLATE
