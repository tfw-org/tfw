package tfw.immutable.ibaf.objectibaf;

import java.io.IOException;
import tfw.immutable.iba.objectiba.ObjectIba;

/**
 * This interface defines a factory that creates ObjectIba objects.
 */
public interface ObjectIbaFactory<T> {
    /**
     * Create a ObjectIba object.
     *
     * @return the ObjectIba object.
     */
    ObjectIba<T> create() throws IOException;
}
// AUTO GENERATED FROM TEMPLATE
