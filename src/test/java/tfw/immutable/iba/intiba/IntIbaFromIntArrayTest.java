package tfw.immutable.iba.intiba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class IntIbaFromIntArrayTest {
    @Test
    void validTest() throws Exception {
        final int[] source = new int[10];
        final int[] destination = new int[10];

        Arrays.fill(source, 1);

        try (IntIba iba = IntIbaFromIntArray.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.TEN);

            iba.get(destination, 0, BigInteger.ZERO, destination.length);

            assertThat(destination).isEqualTo(source);
        }
    }

    @Test
    void emptyArrayTest() throws Exception {
        final int[] source = new int[0];

        try (IntIba iba = IntIbaFromIntArray.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.ZERO);
        }
    }

    @Test
    void closedTest() throws Exception {
        final int[] source = new int[1];
        final int[] destination = new int[1];
        final IntIba iba = IntIbaFromIntArray.create(source);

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
