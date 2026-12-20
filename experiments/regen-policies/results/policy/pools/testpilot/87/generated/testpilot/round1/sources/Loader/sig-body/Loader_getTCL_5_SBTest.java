package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link Loader#getTCL()}.
 *
 * The method simply returns {@code Thread.currentThread().getContextClassLoader()}.
 * This test verifies that the returned loader is exactly the one that is set on the
 * current thread at the moment of invocation.
 */
public class Loader_getTCL_5_SBTest {

    @Test
    public void testGetTCL() {
        // Preserve the original context class loader so we can restore it after the test.
        ClassLoader original = Thread.currentThread().getContextClassLoader();

        // Create a distinct class loader for the test.
        // Using an empty URL array guarantees a new instance that is not equal to the original.
        ClassLoader testLoader = new URLClassLoader(new URL[0], null);

        try {
            // Install the test class loader as the thread's context class loader.
            Thread.currentThread().setContextClassLoader(testLoader);

            // Invoke the method under test.
            ClassLoader result = Loader.getTCL();

            // The result must be the exact same instance we set.
            assertSame("Loader.getTCL() should return the thread's context class loader",
                       testLoader, result);
        } finally {
            // Restore the original context class loader to avoid side‑effects on other tests.
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
