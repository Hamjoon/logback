package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getTCL_5_STest {

    @Test
    public void testGetTCL() {
        // Preserve the original thread context class loader
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        // Create a distinct class loader for testing
        ClassLoader testLoader = new ClassLoader(original) {
            // No additional behavior needed; the identity is sufficient
        };
        try {
            // Install the test class loader as the thread context class loader
            Thread.currentThread().setContextClassLoader(testLoader);
            // Invoke the method under test
            ClassLoader result = Loader.getTCL();
            // Verify that the returned loader is exactly the one we set
            assertSame("Loader.getTCL() should return the current thread's context class loader",
                       testLoader, result);
        } finally {
            // Restore the original class loader to avoid side‑effects on other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
