package tfw.immutable.ibaf.byteibaf;

import java.io.IOException;
import tfw.immutable.iba.byteiba.ByteIba;

/**
 * This interface defines a factory that creates ByteIba objects.
 */
public interface ByteIbaFactory {
    /**
     * Create a ByteIba object.
     *
     * @return the ByteIba object.
     */
    ByteIba create() throws IOException;
}
// AUTO GENERATED FROM TEMPLATE
