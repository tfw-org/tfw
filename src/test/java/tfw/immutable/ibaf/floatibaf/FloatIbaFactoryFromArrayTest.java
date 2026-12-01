package tfw.immutable.ibaf.floatibaf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.iba.floatiba.FloatIba;

final class FloatIbaFactoryFromArrayTest {
    @Test
    void createTest() throws Exception {
        final float[] expected = {0.0f, 1.0f, 0.0f};
        final float[] actual = new float[expected.length];

        final FloatIbaFactory factory = FloatIbaFactoryFromArray.create(expected);

        try (FloatIba first = factory.create();
                FloatIba second = factory.create()) {
            assertThat(first).isNotSameAs(second);
            assertThat(first.length()).isEqualTo(BigInteger.valueOf(expected.length));

            first.get(actual, 0, BigInteger.ZERO, actual.length);

            assertThat(actual).isEqualTo(expected);

            first.close();

            // Closing one instance must not affect another instance from the factory.
            assertThat(second.length()).isEqualTo(BigInteger.valueOf(expected.length));

            second.get(actual, 0, BigInteger.ZERO, actual.length);

            assertThat(actual).isEqualTo(expected);
        }
    }

    @Test
    void nullArrayTest() {
        final FloatIbaFactory factory = FloatIbaFactoryFromArray.create(null);

        assertThatThrownBy(factory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array (=null) == null not allowed!");
    }
}
// AUTO GENERATED FROM TEMPLATE
