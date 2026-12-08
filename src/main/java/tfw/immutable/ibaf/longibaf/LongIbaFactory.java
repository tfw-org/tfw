package tfw.immutable.ibaf.longibaf;

import java.io.IOException;
import tfw.immutable.iba.longiba.LongIba;

/**
 * This interface defines a factory that creates LongIba objects.
 */
public interface LongIbaFactory {
    /**
     * Create a LongIba object.
     *
     * @return the LongIba object.
     */
    LongIba create() throws IOException;
}
// AUTO GENERATED FROM TEMPLATE
