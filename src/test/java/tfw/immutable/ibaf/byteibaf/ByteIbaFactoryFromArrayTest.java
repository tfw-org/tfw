package tfw.immutable.ibaf.byteibaf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.iba.byteiba.ByteIba;

final class ByteIbaFactoryFromArrayTest {
    @Test
    void createTest() throws Exception {
        final byte[] expected = {(byte) 0, (byte) 1, (byte) 0};
        final byte[] actual = new byte[expected.length];

        final ByteIbaFactory factory = ByteIbaFactoryFromArray.create(expected);

        try (ByteIba first = factory.create();
                ByteIba second = factory.create()) {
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
        final ByteIbaFactory factory = ByteIbaFactoryFromArray.create(null);

        assertThatThrownBy(factory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array (=null) == null not allowed!");
    }
}
// AUTO GENERATED FROM TEMPLATE
