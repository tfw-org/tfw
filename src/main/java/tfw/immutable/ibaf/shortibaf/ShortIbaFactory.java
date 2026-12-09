package tfw.immutable.ibaf.shortibaf;

import java.io.IOException;
import tfw.immutable.iba.shortiba.ShortIba;

/**
 * This interface defines a factory that creates ShortIba objects.
 */
public interface ShortIbaFactory {
    /**
     * Create a ShortIba object.
     *
     * @return the ShortIba object.
     */
    ShortIba create() throws IOException;
}
// AUTO GENERATED FROM TEMPLATE
