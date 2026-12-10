// booleaniba,byteiba,chariba,doubleiba,floatiba,intiba,longiba,objectiba,shortiba
package ${PACKAGE};

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.math.BigInteger;
import org.junit.jupiter.api.Test;

class Abstract${NAME}IbaTest {
    private static final BigInteger BIG_INTEGER_ZERO = BigInteger.ZERO;
    private static final BigInteger BIG_INTEGER_ONE = BigInteger.ONE;
    private static final BigInteger BIG_INTEGER_NEGATIVE_ONE = BigInteger.valueOf(-1);

    @Test
    void closeTest() throws IOException {
        try (TestAbstract${NAME}Iba tabi = new TestAbstract${NAME}Iba()) {
            final ${TYPE}[] array = new ${TYPE}[10];

            assertThat(tabi.getCloseImplCalls()).isZero();
            assertThat(tabi.length()).isEqualTo(BigInteger.valueOf(5));
            tabi.get(array, 0, BIG_INTEGER_ZERO, 5);

            tabi.close();

            assertThat(tabi.getCloseImplCalls()).isEqualTo(1);
            assertThatThrownBy(tabi::length)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("This object is closed!");
            assertThatThrownBy(() -> tabi.get(null, 0, BIG_INTEGER_ZERO, 1))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("This object is closed!");

            tabi.close();

            assertThat(tabi.getCloseImplCalls()).isEqualTo(1);
            assertThatThrownBy(tabi::length)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("This object is closed!");
        }
    }

    @Test
    void getTest() throws IOException {
        try (TestAbstract${NAME}Iba tabi = new TestAbstract${NAME}Iba()) {
            final ${TYPE}[] array = new ${TYPE}[10];

            tabi.get(array, 0, BIG_INTEGER_ZERO, 0);

            assertThat(tabi.getImplCalls()).isZero();

            tabi.get(array, 2, BIG_INTEGER_ONE, 2);

            assertThat(tabi.getImplCalls()).isEqualTo(1);
            assertThat(tabi.getLastArray()).isSameAs(array);
            assertThat(tabi.getLastArrayOffset()).isEqualTo(2);
            assertThat(tabi.getLastIbaStart()).isEqualTo(BIG_INTEGER_ONE);
            assertThat(tabi.getLastLength()).isEqualTo(2);
        }
    }

    @Test
    void argumentsTest() throws IOException {
        try (TestAbstract${NAME}Iba tabi = new TestAbstract${NAME}Iba()) {
            final ${TYPE}[] array = new ${TYPE}[10];

            assertThatThrownBy(() -> tabi.get(null, 0, BIG_INTEGER_ZERO, 1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("array (=null) == null not allowed!");
            assertThatThrownBy(() -> tabi.get(array, -1, BIG_INTEGER_ZERO, 1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("arrayOffset (=-1) < 0 not allowed!");
            assertThatThrownBy(() -> tabi.get(array, 0, BIG_INTEGER_NEGATIVE_ONE, 1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("ibaStart (=-1) < 0 not allowed!");
            assertThatThrownBy(() -> tabi.get(array, 0, BIG_INTEGER_ZERO, -1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("length (=-1) < 0 not allowed!");
            assertThatThrownBy(() -> tabi.get(array, 0, BIG_INTEGER_ZERO, 6))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("length (=6) > ibaLength-ibaStart (=5) not allowed!");
            assertThatThrownBy(() -> tabi.get(array, 9, BIG_INTEGER_ZERO, 2))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("length (=2) > arrayLength-arrayOffset (=1) not allowed!");
        }
    }

    private static class TestAbstract${NAME}Iba extends Abstract${NAME}Iba${TEMPLATE} {
        private int closeImplCalls = 0;
        private int getImplCalls = 0;
        private ${TYPE}[] lastArray;
        private int lastArrayOffset;
        private BigInteger lastIbaStart;
        private int lastLength;

        private int getCloseImplCalls() {
            return closeImplCalls;
        }

        private int getImplCalls() {
            return getImplCalls;
        }

        private ${TYPE}[] getLastArray() {
            return lastArray;
        }

        private int getLastArrayOffset() {
            return lastArrayOffset;
        }

        private BigInteger getLastIbaStart() {
            return lastIbaStart;
        }

        private int getLastLength() {
            return lastLength;
        }

        @Override
        protected void closeImpl() throws IOException {
            closeImplCalls++;
        }

        @Override
        protected BigInteger lengthImpl() throws IOException {
            return BigInteger.valueOf(5);
        }

        @Override
        protected void getImpl(${TYPE}[] array, int arrayOffset, BigInteger ibaStart, int length) throws IOException {
            getImplCalls++;
            lastArray = array;
            lastArrayOffset = arrayOffset;
            lastIbaStart = ibaStart;
            lastLength = length;
        }
    }
}
