package tfw.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.Closeable;
import java.io.IOException;
import org.junit.jupiter.api.Test;

final class CreationHelperTest {
    @Test
    void nullArgumentsTest() {
        assertThatThrownBy(() -> CreationHelper.create(null, () -> {}))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("creationOperation (=null) == null not allowed!");

        assertThatThrownBy(() -> CreationHelper.create(() -> "result", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("failureCleanup (=null) == null not allowed!");

        assertThatThrownBy(() -> CreationHelper.closeAll((Closeable[]) null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("closeables (=null) == null not allowed!");

        assertThatThrownBy(() -> CreationHelper.closeAll((Closeable) null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("closeable (=null) == null not allowed!");
    }

    @Test
    void successfulCreationTest() throws IOException {
        final boolean[] cleanupCalled = {false};

        final String result = CreationHelper.create(() -> "result", () -> cleanupCalled[0] = true);

        assertThat(result).isEqualTo("result");
        assertThat(cleanupCalled[0]).isFalse();
    }

    @Test
    void creationIOExceptionTest() {
        final IOException expected = new IOException("creation failure");
        final boolean[] cleanupCalled = {false};

        assertThatThrownBy(() -> CreationHelper.create(
                        () -> {
                            throw expected;
                        },
                        () -> cleanupCalled[0] = true))
                .isSameAs(expected)
                .hasMessage("creation failure");

        assertThat(cleanupCalled[0]).isTrue();
    }

    @Test
    void creationRuntimeExceptionTest() {
        final IllegalArgumentException expected = new IllegalArgumentException("creation failure");
        final boolean[] cleanupCalled = {false};

        assertThatThrownBy(() -> CreationHelper.create(
                        () -> {
                            throw expected;
                        },
                        () -> cleanupCalled[0] = true))
                .isSameAs(expected)
                .hasMessage("creation failure");

        assertThat(cleanupCalled[0]).isTrue();
    }

    @Test
    void cleanupIOExceptionTest() {
        final IOException expected = new IOException("creation failure");
        final IOException cleanupException = new IOException("cleanup failure");

        assertThatThrownBy(() -> CreationHelper.create(
                        () -> {
                            throw expected;
                        },
                        () -> {
                            throw cleanupException;
                        }))
                .isSameAs(expected)
                .hasMessage("creation failure")
                .satisfies(exception -> assertThat(exception.getSuppressed()).containsExactly(cleanupException));
    }

    @Test
    void cleanupRuntimeExceptionTest() {
        final IOException expected = new IOException("creation failure");
        final IllegalStateException cleanupException = new IllegalStateException("cleanup failure");

        assertThatThrownBy(() -> CreationHelper.create(
                        () -> {
                            throw expected;
                        },
                        () -> {
                            throw cleanupException;
                        }))
                .isSameAs(expected)
                .hasMessage("creation failure")
                .satisfies(exception -> assertThat(exception.getSuppressed()).containsExactly(cleanupException));
    }

    @Test
    void sameExceptionDuringCleanupTest() {
        final IOException expected = new IOException("creation failure");

        assertThatThrownBy(() -> CreationHelper.create(
                        () -> {
                            throw expected;
                        },
                        () -> {
                            throw expected;
                        }))
                .isSameAs(expected)
                .hasMessage("creation failure");

        assertThat(expected.getSuppressed()).isEmpty();
    }

    @Test
    void closeAllSuccessfulTest() throws IOException {
        final boolean[] firstClosed = {false};
        final boolean[] secondClosed = {false};

        CreationHelper.closeAll(() -> firstClosed[0] = true, () -> secondClosed[0] = true);

        assertThat(firstClosed[0]).isTrue();
        assertThat(secondClosed[0]).isTrue();
    }

    @Test
    void closeAllIOExceptionTest() {
        final IOException firstException = new IOException("first close failure");
        final IOException secondException = new IOException("second close failure");

        final boolean[] firstClosed = {false};
        final boolean[] secondClosed = {false};

        assertThatThrownBy(() -> CreationHelper.closeAll(
                        (Closeable) () -> {
                            firstClosed[0] = true;
                            throw firstException;
                        },
                        (Closeable) () -> {
                            secondClosed[0] = true;
                            throw secondException;
                        }))
                .isSameAs(firstException)
                .hasMessage("first close failure")
                .satisfies(exception -> assertThat(exception.getSuppressed()).containsExactly(secondException));

        assertThat(firstClosed[0]).isTrue();
        assertThat(secondClosed[0]).isTrue();
    }

    @Test
    void closeAllRuntimeExceptionTest() {
        final IllegalStateException firstException = new IllegalStateException("first close failure");
        final IOException secondException = new IOException("second close failure");

        assertThatThrownBy(() -> CreationHelper.closeAll(
                        (Closeable) () -> {
                            throw firstException;
                        },
                        (Closeable) () -> {
                            throw secondException;
                        }))
                .isSameAs(firstException)
                .hasMessage("first close failure")
                .satisfies(exception -> assertThat(exception.getSuppressed()).containsExactly(secondException));
    }

    @Test
    void closeAllSameExceptionTest() {
        final IOException expected = new IOException("close failure");

        assertThatThrownBy(() -> CreationHelper.closeAll(
                        (Closeable) () -> {
                            throw expected;
                        },
                        (Closeable) () -> {
                            throw expected;
                        }))
                .isSameAs(expected)
                .hasMessage("close failure");

        assertThat(expected.getSuppressed()).isEmpty();
    }
}
