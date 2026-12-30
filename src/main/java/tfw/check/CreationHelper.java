package tfw.check;

import java.io.Closeable;
import java.io.IOException;

/**
 * Utility methods for safely creating objects that take ownership of resources.
 */
public final class CreationHelper {
    private CreationHelper() {
        // non-instantiable class
    }

    /**
     * An operation that creates an object.
     *
     * @param <T> the type of object created
     */
    @FunctionalInterface
    public interface CreationOperation<T> {
        T create() throws IOException;
    }

    /**
     * An operation that cleans up resources when creation fails.
     */
    @FunctionalInterface
    public interface FailureCleanup {
        void cleanup() throws IOException;
    }

    /**
     * Creates an object and performs cleanup if creation fails.
     *
     * <p>If creation succeeds, the result is returned and cleanup is not
     * performed. If creation fails with an IOException or RuntimeException,
     * failure cleanup is performed before the original exception is rethrown.
     * Any cleanup exception is suppressed on the original exception.
     *
     * @param <T> the type of object created
     * @param creationOperation the operation that creates the object
     * @param failureCleanup the operation that cleans up resources on failure
     * @return the created object
     * @throws IOException if creation fails with an IOException
     */
    public static <T> T create(final CreationOperation<T> creationOperation, final FailureCleanup failureCleanup)
            throws IOException {
        Arguments.checkNotNull(creationOperation, "creationOperation");
        Arguments.checkNotNull(failureCleanup, "failureCleanup");

        try {
            return creationOperation.create();
        } catch (final IOException | RuntimeException exception) {
            try {
                failureCleanup.cleanup();
            } catch (final IOException | RuntimeException cleanupException) {
                if (cleanupException != exception) {
                    exception.addSuppressed(cleanupException);
                }
            }

            throw exception;
        }
    }

    /**
     * Closes all supplied resources, attempting every close even if an earlier
     * close fails.
     *
     * <p>The first cleanup exception is thrown, with subsequent cleanup
     * exceptions suppressed on it.
     *
     * @param closeables the resources to close
     * @throws IOException if any resource fails to close with an IOException
     */
    public static void closeAll(final Closeable... closeables) throws IOException {
        Arguments.checkNotNull(closeables, "closeables");

        for (final Closeable closeable : closeables) {
            Arguments.checkNotNull(closeable, "closeable");
        }

        Exception firstException = null;

        for (final Closeable closeable : closeables) {
            try {
                closeable.close();
            } catch (final IOException | RuntimeException exception) {
                if (firstException == null) {
                    firstException = exception;
                } else if (firstException != exception) {
                    firstException.addSuppressed(exception);
                }
            }
        }

        if (firstException instanceof IOException) {
            throw (IOException) firstException;
        }

        if (firstException instanceof RuntimeException) {
            throw (RuntimeException) firstException;
        }
    }
}
