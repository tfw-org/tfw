package tfw.immutable.ibaf.doubleibaf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.iba.doubleiba.DoubleIba;

final class DoubleIbaFactoryFromArrayTest {
    @Test
    void createTest() throws Exception {
        final double[] expected = {0.0, 1.0, 0.0};
        final double[] actual = new double[expected.length];

        final DoubleIbaFactory factory = DoubleIbaFactoryFromArray.create(expected);

        try (DoubleIba first = factory.create();
                DoubleIba second = factory.create()) {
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
        final DoubleIbaFactory factory = DoubleIbaFactoryFromArray.create(null);

        assertThatThrownBy(factory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array (=null) == null not allowed!");
    }
}
// AUTO GENERATED FROM TEMPLATE
