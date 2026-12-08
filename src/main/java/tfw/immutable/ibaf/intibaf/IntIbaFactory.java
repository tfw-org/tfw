package tfw.immutable.ibaf.intibaf;

import java.io.IOException;
import tfw.immutable.iba.intiba.IntIba;

/**
 * This interface defines a factory that creates IntIba objects.
 */
public interface IntIbaFactory {
    /**
     * Create a IntIba object.
     *
     * @return the IntIba object.
     */
    IntIba create() throws IOException;
}
// AUTO GENERATED FROM TEMPLATE
