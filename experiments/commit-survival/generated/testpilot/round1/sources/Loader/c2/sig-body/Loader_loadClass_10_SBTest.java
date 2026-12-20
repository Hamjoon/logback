package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Loader#loadClass(String)}.
 * The test forces the thread‑context class loader to fail for a known class
 * and verifies that {@code Loader.loadClass} correctly falls back to
 * {@code Class.forName}.
 */
public class Loader_loadClass_10_SBTest {

    /**
     * A simple class used only for loading tests.
     */
    public static class Dummy {
        // no content needed
    }

    @Test
    public void testLoadClass() throws Exception {
        // Preserve original state so we can restore it after the test
        ClassLoader originalTcl = Thread.currentThread().getContextClassLoader();

        // Create a ClassLoader that deliberately fails to load Dummy
        ClassLoader failingLoader = new ClassLoader(originalTcl) {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if (name.equals(Dummy.class.getName())) {
                    throw new ClassNotFoundException("forced failure for testing");
                }
                // delegate to parent for everything else
                return super.loadClass(name);
            }
        };

        // Install the failing loader as the thread‑context class loader
        Thread.currentThread().setContextClassLoader(failingLoader);

        // Ensure Loader will try the TCL first (ignoreTCL = false)
        Field ignoreTclField = Loader.class.getDeclaredField("ignoreTCL");
        ignoreTclField.setAccessible(true);
        boolean previousIgnoreTcl = ignoreTclField.getBoolean(null);
        ignoreTclField.setBoolean(null, false);

        try {
            // Attempt to load Dummy via Loader.loadClass
            Class<?> loaded = Loader.loadClass(Dummy.class.getName());

            // The fallback to Class.forName should have succeeded,
            // therefore the returned class must be the same as Dummy.class
            assertEquals("Loader should fall back to Class.forName and return the correct class",
                         Dummy.class, loaded);
        } finally {
            // Restore original static flag and thread‑context class loader
            ignoreTclField.setBoolean(null, previousIgnoreTcl);
            Thread.currentThread().setContextClassLoader(originalTcl);
        }
    }
}
