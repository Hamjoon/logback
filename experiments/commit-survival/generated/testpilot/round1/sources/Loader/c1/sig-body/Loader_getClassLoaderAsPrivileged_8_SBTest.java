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

        // The privileged method should return the same class loader as the direct call
        assertSame("Loader.getClassLoaderAsPrivileged should return the class's own ClassLoader",
                directLoader, privilegedLoader);
    }
}
