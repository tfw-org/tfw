package tfw.immutable.ibaf.booleanibaf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.iba.booleaniba.BooleanIba;

final class BooleanIbaFactoryFromBooleanArrayTest {
    @Test
    void createTest() throws Exception {
        final boolean[] expected = {false, true, false};
        final boolean[] actual = new boolean[expected.length];

        final BooleanIbaFactory factory = BooleanIbaFactoryFromBooleanArray.create(expected);

        final BooleanIba first = factory.create();

        try (BooleanIba second = factory.create()) {
            assertThat(first).isNotSameAs(second);
            assertThat(first.length()).isEqualTo(BigInteger.valueOf(expected.length));

            first.get(actual, 0, BigInteger.ZERO, actual.length);

            assertThat(actual).isEqualTo(expected);

            first.close();

            // Closing one instance must not affect another instance.
            assertThat(second.length()).isEqualTo(BigInteger.valueOf(expected.length));

            second.get(actual, 0, BigInteger.ZERO, actual.length);

            assertThat(actual).isEqualTo(expected);
        }
    }

    @Test
    void nullArrayTest() {
        final BooleanIbaFactory factory = BooleanIbaFactoryFromBooleanArray.create(null);

        assertThatThrownBy(factory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array == null not allowed!");
    }
}
// AUTO GENERATED FROM TEMPLATE
