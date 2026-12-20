package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getTCL_5_SBTest {

    @Test
    public void testGetTCL() {
        // Preserve the original context class loader so we can restore it after the test
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            // Install a custom class loader for the current thread
            ClassLoader custom = new ClassLoader() {
                // No additional behavior needed; just a distinct instance
            };
            Thread.currentThread().setContextClassLoader(custom);

            // Invoke the method under test
            ClassLoader result = Loader.getTCL();

            // Verify that the returned class loader is exactly the one we set
            assertSame("Loader.getTCL should return the thread's context class loader", custom, result);
        } finally {
            // Restore the original class loader to avoid side‑effects on other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
