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
        // Preserve the original thread context class loader
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            // Verify that the method returns the current TCL when no change is made
            ClassLoader defaultResult = Loader.getTCL();
            assertNotNull("TCL should never be null", defaultResult);
            assertSame("Default TCL should match Thread's context class loader", original, defaultResult);

            // Install a custom class loader and verify that getTCL() reflects the change
            URL[] emptyUrls = new URL[0];
            ClassLoader custom = new URLClassLoader(emptyUrls, null);
            Thread.currentThread().setContextClassLoader(custom);

            ClassLoader customResult = Loader.getTCL();
            assertNotNull("Custom TCL should never be null", customResult);
            assertSame("TCL should reflect the custom class loader set on the thread", custom, customResult);
        } finally {
            // Restore the original class loader to avoid side‑effects for other tests
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
