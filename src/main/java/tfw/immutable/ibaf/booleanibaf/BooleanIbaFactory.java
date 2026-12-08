package tfw.immutable.ibaf.booleanibaf;

import java.io.IOException;
import tfw.immutable.iba.booleaniba.BooleanIba;

/**
 * This interface defines a factory that creates BooleanIba objects.
 */
public interface BooleanIbaFactory {
    /**
     * Create a BooleanIba object.
     *
     * @return the BooleanIba object.
     */
    BooleanIba create() throws IOException;
}
// AUTO GENERATED FROM TEMPLATE
