package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Loader#loadClass(String)}.
 */
public class Loader_loadClass_10_SBDTest {

    @Test
    public void testLoadClass() throws Exception {
        // Preserve original state
        ClassLoader originalTCL = Thread.currentThread().getContextClassLoader();
        Field ignoreTCLField = Loader.class.getDeclaredField("ignoreTCL");
        ignoreTCLField.setAccessible(true);
        boolean originalIgnoreTCL = ignoreTCLField.getBoolean(null);

        try {
            // -----------------------------------------------------------------
            // 1) Verify that the method falls back to Class.forName when the
            //    thread‑context class loader cannot load the class.
            // -----------------------------------------------------------------
            // Force the method to use the TCL (ignoreTCL = false)
            ignoreTCLField.setBoolean(null, false);

            // Install a TCL that always fails
            ClassLoader failingTCL = new ClassLoader() {
                @Override
                public Class<?> loadClass(String name) throws ClassNotFoundException {
                    throw new ClassNotFoundException("forced failure for " + name);
                }
            };
            Thread.currentThread().setContextClassLoader(failingTCL);

            // The class should still be loaded via Class.forName
            Class<?> stringClass = Loader.loadClass("java.lang.String");
            assertEquals("Loader should return java.lang.String class", String.class, stringClass);

            // -----------------------------------------------------------------
            // 2) Verify that a non‑existent class results in ClassNotFoundException.
            // -----------------------------------------------------------------
            try {
                Loader.loadClass("com.example.DoesNotExist");
                fail("Expected ClassNotFoundException for a non‑existent class");
            } catch (ClassNotFoundException e) {
                // expected – optionally assert the message contains the class name
                assertTrue(e.getMessage().contains("com.example.DoesNotExist"));
            }

        } finally {
            // Restore original state to avoid side effects on other tests
            Thread.currentThread().setContextClassLoader(originalTCL);
            ignoreTCLField.setBoolean(null, originalIgnoreTCL);
        }
    }
}
