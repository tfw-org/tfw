package tfw.immutable.iisf.bitiisf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import org.junit.jupiter.api.Test;
import tfw.immutable.iis.bitiis.BitIis;
import tfw.immutable.ila.bitila.BitIla;
import tfw.immutable.ila.bitila.BitIlaFromLongIla;
import tfw.immutable.ila.bitila.BitIlaUtil;
import tfw.immutable.ila.longila.LongIla;
import tfw.immutable.ila.longila.LongIlaFromArray;

final class BitIisFactoryFromBitIlaTest {
    @Test
    void argumentsTest() {
        assertThatThrownBy(() -> BitIisFactoryFromBitIla.create(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryTest() throws IOException {
        final int numberOfBits = 12;
        final long[] expectedArray = new long[1];

        for (int i = 0; i < numberOfBits; i++) {
            BitIlaUtil.setBit(expectedArray, i, 1);
        }

        final LongIla longIla = LongIlaFromArray.create(expectedArray);
        final BitIla ila = BitIlaFromLongIla.create(longIla, 0, numberOfBits);
        final BitIisFactory iisf = BitIisFactoryFromBitIla.create(ila);

        try (BitIis iis = iisf.create()) {
            final long[] actualArray = new long[expectedArray.length];

            assertThat(iis.read(actualArray, 0, numberOfBits)).isEqualTo(numberOfBits);
            assertThat(actualArray).isEqualTo(expectedArray);
            assertThat(iis.read(new long[1], 0, 1)).isEqualTo(-1);
        }
    }
}
