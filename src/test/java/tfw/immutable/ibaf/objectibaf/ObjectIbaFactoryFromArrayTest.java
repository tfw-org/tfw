package tfw.immutable.ibaf.objectibaf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import tfw.immutable.iba.objectiba.ObjectIba;

final class ObjectIbaFactoryFromArrayTest {
    @Test
    void createTest() throws Exception {
        final Object[] expected = {Object.class, String.class, Object.class};
        final Object[] actual = new Object[expected.length];

        final ObjectIbaFactory<Object> factory = ObjectIbaFactoryFromArray.create(expected);

        try (ObjectIba<Object> first = factory.create();
                ObjectIba<Object> second = factory.create()) {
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
        final ObjectIbaFactory<Object> factory = ObjectIbaFactoryFromArray.create(null);

        assertThatThrownBy(factory::create)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("array (=null) == null not allowed!");
    }
}
// AUTO GENERATED FROM TEMPLATE
