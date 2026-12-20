package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderAsPrivileged_8_SBTest {

    @Test
    public void testGetClassLoaderAsPrivileged() {
        // Obtain the class loader via the privileged method
        ClassLoader privilegedLoader = Loader.getClassLoaderAsPrivileged(Loader.class);
        // Obtain the class loader directly for comparison
        ClassLoader directLoader = Loader.class.getClassLoader();

        // If the class is loaded by the bootstrap class loader, both values will be null.
        // Otherwise they should be the same instance.
        if (directLoader == null) {
            assertNull("When the class is loaded by the bootstrap class loader, "
                    + "Loader.getClassLoaderAsPrivileged should return null", privilegedLoader);
        } else {
            assertSame("Loader.getClassLoaderAsPrivileged should return the class's own ClassLoader",
                    directLoader, privilegedLoader);
        }
    }
}
