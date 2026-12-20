package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getTCL_5_SBDTest {

    @Test
    public void testGetTCL() {
        // Preserve the original context class loader so we can restore it after the test
        ClassLoader original = Thread.currentThread().getContextClassLoader();

        // Create a distinct dummy class loader for testing
        ClassLoader dummy = new ClassLoader(original) {
            // No additional behavior needed; the identity is sufficient
        };

        try {
            // Install the dummy class loader as the thread context class loader
            Thread.currentThread().setContextClassLoader(dummy);

            // Invoke the method under test
            ClassLoader result = Loader.getTCL();

            // Verify that the returned loader is exactly the one we set
            assertNotNull("Loader.getTCL() should not return null", result);
            assertSame("Loader.getTCL() should return the thread's context class loader", dummy, result);
        } finally {
            // Restore the original context class loader to avoid side‑effects for other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
