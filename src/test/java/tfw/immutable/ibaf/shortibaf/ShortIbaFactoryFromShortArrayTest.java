package tfw.immutable.ibaf.shortibaf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.iba.shortiba.ShortIba;

final class ShortIbaFactoryFromShortArrayTest {
    @Test
    void createTest() throws Exception {
        final short[] expected = {(short) 0, (short) 1, (short) 0};
        final short[] actual = new short[expected.length];

        final ShortIbaFactory factory = ShortIbaFactoryFromShortArray.create(expected);

        final ShortIba first = factory.create();

        try (ShortIba second = factory.create()) {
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
        final ShortIbaFactory factory = ShortIbaFactoryFromShortArray.create(null);

        assertThatThrownBy(factory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array == null not allowed!");
    }
}
// AUTO GENERATED FROM TEMPLATE
