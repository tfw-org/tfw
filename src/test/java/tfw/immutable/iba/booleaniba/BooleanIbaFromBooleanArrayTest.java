package tfw.immutable.iba.booleaniba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class BooleanIbaFromBooleanArrayTest {
    @Test
    void validTest() throws Exception {
        final boolean[] source = new boolean[10];
        final boolean[] destination = new boolean[10];

        Arrays.fill(source, true);

        try (BooleanIba iba = BooleanIbaFromBooleanArray.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.TEN);

            iba.get(destination, 0, BigInteger.ZERO, destination.length);

            assertThat(destination).isEqualTo(source);
        }
    }

    @Test
    void emptyArrayTest() throws Exception {
        final boolean[] source = new boolean[0];

        try (BooleanIba iba = BooleanIbaFromBooleanArray.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.ZERO);
        }
    }

    @Test
    void closedTest() throws Exception {
        final boolean[] source = new boolean[1];
        final boolean[] destination = new boolean[1];
        final BooleanIba iba = BooleanIbaFromBooleanArray.create(source);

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
