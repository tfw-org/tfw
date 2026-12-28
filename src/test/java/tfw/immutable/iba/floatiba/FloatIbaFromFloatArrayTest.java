package tfw.immutable.iba.floatiba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class FloatIbaFromFloatArrayTest {
    @Test
    void validTest() throws Exception {
        final float[] source = new float[10];
        final float[] destination = new float[10];

        Arrays.fill(source, 1.0f);

        try (FloatIba iba = FloatIbaFromFloatArray.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.TEN);

            iba.get(destination, 0, BigInteger.ZERO, destination.length);

            assertThat(destination).isEqualTo(source);
        }
    }

    @Test
    void emptyArrayTest() throws Exception {
        final float[] source = new float[0];

        try (FloatIba iba = FloatIbaFromFloatArray.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.ZERO);
        }
    }

    @Test
    void closedTest() throws Exception {
        final float[] source = new float[1];
        final float[] destination = new float[1];
        final FloatIba iba = FloatIbaFromFloatArray.create(source);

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
