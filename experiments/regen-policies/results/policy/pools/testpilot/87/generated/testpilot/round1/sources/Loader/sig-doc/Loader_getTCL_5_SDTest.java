package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getTCL_5_SDTest {

    @Test
    public void testGetTCL() {
        // Preserve the original thread context class loader
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            // Install a custom class loader as the thread context class loader
            ClassLoader custom = new ClassLoader() {
                // No additional behavior needed
            };
            Thread.currentThread().setContextClassLoader(custom);

            // Invoke the method under test
            ClassLoader result = Loader.getTCL();

            // Verify that the method returns the custom loader we set
            assertNotNull("Loader.getTCL() should not return null", result);
            assertSame("Loader.getTCL() should return the thread context class loader", custom, result);
        } finally {
            // Restore the original class loader to avoid side‑effects for other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
