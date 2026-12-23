package tfw.immutable.iba.byteiba;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class ByteIbaFromArrayTest {
    private static final BigInteger TWO = BigInteger.valueOf(2);
    private static final BigInteger THREE = BigInteger.valueOf(3);
    private static final BigInteger FOUR = BigInteger.valueOf(4);

    @Test
    void parameterTest() {
        assertThatThrownBy(() -> ByteIbaFromArray.create(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array (=null) == null not allowed!");
    }

    @Test
    void validTest() throws Exception {
        final byte[] expectedArray = new byte[10];
        final byte[] actualArray = expectedArray.clone();

        Arrays.fill(actualArray, (byte) 0);
        Arrays.fill(expectedArray, (byte) 1);

        try (ByteIba iba = ByteIbaFromArray.create(expectedArray)) {
            assertThat(iba.length()).isEqualTo(BigInteger.TEN);

            iba.get(actualArray, 0, BigInteger.ZERO, actualArray.length);

            assertThat(actualArray).isEqualTo(expectedArray);
        }
    }

    @Test
    void boundaryTest() throws Exception {
        final byte[] source = {(byte) 1, (byte) 1, (byte) 1};
        final byte[] destination = new byte[3];

        try (ByteIba iba = ByteIbaFromArray.create(source)) {
            iba.get(destination, 0, BigInteger.ZERO, 3);
            assertThat(destination).isEqualTo(source);

            // An empty range at the exact end of either array is valid.
            iba.get(destination, destination.length, THREE, 0);
            iba.get(destination, 0, THREE, 0);

            // Empty ranges beyond either end are invalid.
            assertThatThrownBy(() -> iba.get(destination, destination.length + 1, THREE, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("length (=0) > arrayLength-arrayOffset (=-1) not allowed!");
            assertThatThrownBy(() -> iba.get(destination, 0, FOUR, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("length (=0) > ibaLength-ibaStart (=-1) not allowed!");
        }
    }

    @Test
    void invalidRangeTest() throws Exception {
        final byte[] source = new byte[3];
        final byte[] destination = new byte[3];

        try (ByteIba iba = ByteIbaFromArray.create(source)) {
            assertThatThrownBy(() -> iba.get(destination, -1, BigInteger.ZERO, 1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("arrayOffset (=-1) < 0 not allowed!");
            assertThatThrownBy(() -> iba.get(destination, 0, BigInteger.ZERO, -1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("length (=-1) < 0 not allowed!");
            assertThatThrownBy(() -> iba.get(destination, 2, BigInteger.ZERO, 2))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("length (=2) > arrayLength-arrayOffset (=1) not allowed!");
            assertThatThrownBy(() -> iba.get(destination, 0, TWO, 2))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("length (=2) > ibaLength-ibaStart (=1) not allowed!");
            assertThatThrownBy(() -> iba.get(null, 0, BigInteger.ZERO, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("array (=null) == null not allowed!");
        }
    }

    @Test
    void closedTest() throws Exception {
        final byte[] source = new byte[1];
        final byte[] destination = new byte[1];
        final ByteIba iba = ByteIbaFromArray.create(source);

        iba.close();

        assertThatThrownBy(() -> iba.get(destination, 0, BigInteger.ZERO, 0))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");
    }
}
// AUTO GENERATED FROM TEMPLATE
