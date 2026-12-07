package tfw.immutable.iisf.bitiisf;

import java.io.IOException;
import tfw.immutable.iis.bitiis.BitIis;

/**
 * This interface defines a factory that creates BitIis objects.
 */
public interface BitIisFactory {
    /**
     * Create a BitIis object.
     *
     * @return the BitIis object.
     */
    BitIis create() throws IOException;
}
