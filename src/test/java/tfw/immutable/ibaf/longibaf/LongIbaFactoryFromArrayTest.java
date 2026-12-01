package tfw.immutable.ibaf.longibaf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.iba.longiba.LongIba;

final class LongIbaFactoryFromArrayTest {
    @Test
    void createTest() throws Exception {
        final long[] expected = {0L, 1L, 0L};
        final long[] actual = new long[expected.length];

        final LongIbaFactory factory = LongIbaFactoryFromArray.create(expected);

        try (LongIba first = factory.create();
                LongIba second = factory.create()) {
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
        final LongIbaFactory factory = LongIbaFactoryFromArray.create(null);

        assertThatThrownBy(factory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array (=null) == null not allowed!");
    }
}
// AUTO GENERATED FROM TEMPLATE
