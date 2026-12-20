package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getTCL_5_SBDTest {

    @Test
    public void testGetTCL() {
        // Preserve the original context class loader so we can restore it after the test
        ClassLoader original = Thread.currentThread().getContextClassLoader();

        // Create a distinct ClassLoader instance for testing
        ClassLoader testLoader = new ClassLoader() {
            // No additional behavior needed; the identity of the instance is sufficient
        };

        try {
            // Install the test class loader as the thread context class loader
            Thread.currentThread().setContextClassLoader(testLoader);

            // Invoke the method under test
            ClassLoader result = Loader.getTCL();

            // Verify that the returned loader is exactly the one we set
            assertSame("Loader.getTCL() should return the thread's context class loader",
                       testLoader, result);
        } finally {
            // Restore the original context class loader to avoid side‑effects on other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
