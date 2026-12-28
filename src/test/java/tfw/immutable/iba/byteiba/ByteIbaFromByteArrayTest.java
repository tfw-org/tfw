package tfw.immutable.iba.byteiba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class ByteIbaFromByteArrayTest {
    @Test
    void validTest() throws Exception {
        final byte[] source = new byte[10];
        final byte[] destination = new byte[10];

        Arrays.fill(source, (byte) 1);

        try (ByteIba iba = ByteIbaFromByteArray.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.TEN);

            iba.get(destination, 0, BigInteger.ZERO, destination.length);

            assertThat(destination).isEqualTo(source);
        }
    }

    @Test
    void emptyArrayTest() throws Exception {
        final byte[] source = new byte[0];

        try (ByteIba iba = ByteIbaFromByteArray.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.ZERO);
        }
    }

    @Test
    void closedTest() throws Exception {
        final byte[] source = new byte[1];
        final byte[] destination = new byte[1];
        final ByteIba iba = ByteIbaFromByteArray.create(source);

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
