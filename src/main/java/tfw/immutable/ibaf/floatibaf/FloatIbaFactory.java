package tfw.immutable.ibaf.floatibaf;

import java.io.IOException;
import tfw.immutable.iba.floatiba.FloatIba;

/**
 * This interface defines a factory that creates FloatIba objects.
 */
public interface FloatIbaFactory {
    /**
     * Create a FloatIba object.
     *
     * @return the FloatIba object.
     */
    FloatIba create() throws IOException;
}
// AUTO GENERATED FROM TEMPLATE
