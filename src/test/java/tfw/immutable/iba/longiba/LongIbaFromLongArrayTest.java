package tfw.immutable.iba.longiba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class LongIbaFromLongArrayTest {
    @Test
    void validTest() throws Exception {
        final long[] source = new long[10];
        final long[] destination = new long[10];

        Arrays.fill(source, 1L);

        try (LongIba iba = LongIbaFromLongArray.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.TEN);

            iba.get(destination, 0, BigInteger.ZERO, destination.length);

            assertThat(destination).isEqualTo(source);
        }
    }

    @Test
    void emptyArrayTest() throws Exception {
        final long[] source = new long[0];

        try (LongIba iba = LongIbaFromLongArray.create(source)) {
            assertThat(iba.length()).isEqualTo(BigInteger.ZERO);
        }
    }

    @Test
    void closedTest() throws Exception {
        final long[] source = new long[1];
        final long[] destination = new long[1];
        final LongIba iba = LongIbaFromLongArray.create(source);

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
