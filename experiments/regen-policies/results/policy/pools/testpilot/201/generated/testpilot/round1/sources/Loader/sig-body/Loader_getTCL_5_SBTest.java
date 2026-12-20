package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getTCL_5_SBTest {

    @Test
    public void testGetTCL() {
        // Preserve the original context class loader so we can restore it after the test
        ClassLoader originalTCL = Thread.currentThread().getContextClassLoader();

        // Create a distinct class loader to set as the thread context class loader
        ClassLoader customTCL = new ClassLoader(originalTCL) {
            // No additional behavior needed; the identity is sufficient for the test
        };

        // Install the custom class loader for the current thread
        Thread.currentThread().setContextClassLoader(customTCL);
        try {
            // Invoke the method under test
            ClassLoader result = Loader.getTCL();

            // Verify that the returned class loader is exactly the one we set
            assertSame("Loader.getTCL() should return the thread's context class loader",
                       customTCL, result);
        } finally {
            // Restore the original context class loader to avoid side‑effects on other tests
            Thread.currentThread().setContextClassLoader(originalTCL);
        }
    }
}
