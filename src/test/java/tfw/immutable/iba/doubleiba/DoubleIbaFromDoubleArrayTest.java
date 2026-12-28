package tfw.immutable.iba.doubleiba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class DoubleIbaFromDoubleArrayTest {
    @Test
    void validTest() throws Exception {
        final double[] source = new double[10];
        final double[] destination = new double[10];

        Arrays.fill(source, 1.0);

        try (DoubleIba iba = DoubleIbaFromDoubleArray.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.TEN);

            iba.get(destination, 0, BigInteger.ZERO, destination.length);

            assertThat(destination).isEqualTo(source);
        }
    }

    @Test
    void emptyArrayTest() throws Exception {
        final double[] source = new double[0];

        try (DoubleIba iba = DoubleIbaFromDoubleArray.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.ZERO);
        }
    }

    @Test
    void closedTest() throws Exception {
        final double[] source = new double[1];
        final double[] destination = new double[1];
        final DoubleIba iba = DoubleIbaFromDoubleArray.create(source);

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
