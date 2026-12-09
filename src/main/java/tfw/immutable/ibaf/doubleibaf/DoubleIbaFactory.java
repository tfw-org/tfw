package tfw.immutable.ibaf.doubleibaf;

import java.io.IOException;
import tfw.immutable.iba.doubleiba.DoubleIba;

/**
 * This interface defines a factory that creates DoubleIba objects.
 */
public interface DoubleIbaFactory {
    /**
     * Create a DoubleIba object.
     *
     * @return the DoubleIba object.
     */
    DoubleIba create() throws IOException;
}
// AUTO GENERATED FROM TEMPLATE
