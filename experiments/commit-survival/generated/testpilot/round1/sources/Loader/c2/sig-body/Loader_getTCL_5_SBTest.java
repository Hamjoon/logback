package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link Loader#getTCL()}.
 */
public class Loader_getTCL_5_SBTest {

    @Test
    public void testGetTCL() {
        // Preserve the original context class loader so we can restore it after the test.
        ClassLoader original = Thread.currentThread().getContextClassLoader();

        // Create a distinct class loader for the test.
        ClassLoader custom = new URLClassLoader(new URL[0], original);
        try {
            // Install the custom class loader as the thread context class loader.
            Thread.currentThread().setContextClassLoader(custom);

            // Invoke the method under test.
            ClassLoader result = Loader.getTCL();

            // Verify that the returned class loader is exactly the one we set.
            assertSame("Loader.getTCL() should return the thread's context class loader", custom, result);
        } finally {
            // Restore the original context class loader to avoid side effects on other tests.
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
