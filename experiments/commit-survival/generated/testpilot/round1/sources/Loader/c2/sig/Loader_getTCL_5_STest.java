package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link Loader#getTCL()}.
 */
public class Loader_getTCL_5_STest {

    @Test
    public void testGetTCL() {
        // Preserve the original thread context class loader so we can restore it later.
        ClassLoader originalTCL = Thread.currentThread().getContextClassLoader();

        try {
            // Create a distinct class loader to set as the thread context.
            ClassLoader customTCL = new URLClassLoader(new URL[0], null);
            Thread.currentThread().setContextClassLoader(customTCL);

            // Invoke the method under test.
            ClassLoader returnedTCL = Loader.getTCL();

            // Verify that the returned class loader is exactly the one we set.
            assertSame("Loader.getTCL() should return the current thread's context class loader",
                       customTCL, returnedTCL);
            assertNotNull("Returned class loader must not be null", returnedTCL);
        } finally {
            // Restore the original thread context class loader to avoid side‑effects.
            Thread.currentThread().setContextClassLoader(originalTCL);
        }
    }
}
