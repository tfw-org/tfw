package tfw.immutable.ibaf.bitibaf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.iba.bitiba.BitIba;

final class BitIbaFactoryFromLongArrayTest {
    private static final BigInteger NEGATIVE_ONE = BigInteger.valueOf(-1);
    private static final BigInteger ZERO = BigInteger.ZERO;
    private static final BigInteger EIGHT = BigInteger.valueOf(8);

    @Test
    void parameterTest() {
        final BitIbaFactory nullArrayFactory = BitIbaFactoryFromLongArray.create(null, 0, EIGHT);
        final BitIbaFactory negativeOffsetFactory = BitIbaFactoryFromLongArray.create(new long[1], -1, EIGHT);
        final BitIbaFactory excessiveOffsetFactory = BitIbaFactoryFromLongArray.create(new long[1], 64, EIGHT);
        final BitIbaFactory nullLengthFactory = BitIbaFactoryFromLongArray.create(new long[1], 0, null);
        final BitIbaFactory negativeLengthFactory = BitIbaFactoryFromLongArray.create(new long[1], 0, NEGATIVE_ONE);

        assertThatThrownBy(nullArrayFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array == null not allowed!");

        assertThatThrownBy(negativeOffsetFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=-1) < 0 not allowed!");

        assertThatThrownBy(excessiveOffsetFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("firstLongOffsetInBits (=64) > 63 not allowed!");

        assertThatThrownBy(nullLengthFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=null) == null not allowed!");

        assertThatThrownBy(negativeLengthFactory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("lengthInBits (=-1) < 0 not allowed!");
    }

    @Test
    void createTest() throws Exception {
        final long[] source = {0xA500000000000000L};
        final BitIbaFactory factory = BitIbaFactoryFromLongArray.create(source, 0, EIGHT);

        try (BitIba first = factory.create();
                BitIba second = factory.create()) {
            assertThat(first).isNotSameAs(second);
            assertThat(first.lengthInBits()).isEqualTo(EIGHT);
            assertThat(second.lengthInBits()).isEqualTo(EIGHT);

            final long[] actual = new long[1];

            first.get(actual, 0, ZERO, 8);
            assertThat(actual).containsExactly(0xA500000000000000L);

            second.get(actual, 0, ZERO, 8);
            assertThat(actual).containsExactly(0xA500000000000000L);
        }
    }

    @Test
    void closingOneInstanceDoesNotCloseAnotherTest() throws Exception {
        final BitIbaFactory factory = BitIbaFactoryFromLongArray.create(new long[] {0xA500000000000000L}, 0, EIGHT);

        try (BitIba first = factory.create();
                BitIba second = factory.create()) {
            first.close();

            final long[] actual = new long[1];
            second.get(actual, 0, ZERO, 8);

            assertThat(actual).containsExactly(0xA500000000000000L);
            assertThat(second.lengthInBits()).isEqualTo(EIGHT);
        }
    }
}
