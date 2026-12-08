package tfw.immutable.ibaf.charibaf;

import java.io.IOException;
import tfw.immutable.iba.chariba.CharIba;

/**
 * This interface defines a factory that creates CharIba objects.
 */
public interface CharIbaFactory {
    /**
     * Create a CharIba object.
     *
     * @return the CharIba object.
     */
    CharIba create() throws IOException;
}
// AUTO GENERATED FROM TEMPLATE
