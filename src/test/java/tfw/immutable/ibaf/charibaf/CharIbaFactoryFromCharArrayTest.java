package tfw.immutable.ibaf.charibaf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.iba.chariba.CharIba;

final class CharIbaFactoryFromCharArrayTest {
    @Test
    void createTest() throws Exception {
        final char[] expected = {(char) 0, (char) 1, (char) 0};
        final char[] actual = new char[expected.length];

        final CharIbaFactory factory = CharIbaFactoryFromCharArray.create(expected);

        final CharIba first = factory.create();

        try (CharIba second = factory.create()) {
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
        final CharIbaFactory factory = CharIbaFactoryFromCharArray.create(null);

        assertThatThrownBy(factory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array == null not allowed!");
    }
}
// AUTO GENERATED FROM TEMPLATE
