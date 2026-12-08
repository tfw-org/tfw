package tfw.immutable.ibaf.bitibaf;

import java.io.IOException;
import tfw.immutable.iba.bitiba.BitIba;

/**
 * This interface defines a factory that creates BitIba objects.
 */
public interface BitIbaFactory {
    /**
     * Create a BitIba object.
     *
     * @return the BitIba object.
     */
    BitIba create() throws IOException;
}
