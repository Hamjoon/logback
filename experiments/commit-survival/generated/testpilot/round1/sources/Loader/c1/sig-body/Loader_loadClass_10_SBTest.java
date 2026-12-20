package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Loader#loadClass(String)}.
 * The test verifies both the direct {@code Class.forName} path (when {@code ignoreTCL}
 * is true) and the fallback mechanism when the thread‑context class loader cannot
 * load the requested class.
 */
public class Loader_loadClass_10_SBTest {

    @Test
    public void testLoadClass() throws Exception {
        // Preserve original state so we can restore it after the test
        Field ignoreTCLField = Loader.class.getDeclaredField("ignoreTCL");
        ignoreTCLField.setAccessible(true);
        boolean originalIgnoreTCL = ignoreTCLField.getBoolean(null);
        ClassLoader originalTCL = Thread.currentThread().getContextClassLoader();

        try {
            // -----------------------------------------------------------------
            // 1. Verify the path that uses Class.forName directly (ignoreTCL = true)
            // -----------------------------------------------------------------
            ignoreTCLField.setBoolean(null, true);
            // Even if the context class loader is null, the method should succeed
            Thread.currentThread().setContextClassLoader(null);
            Class<?> stringClass = Loader.loadClass("java.lang.String");
            assertEquals("Should load java.lang.String via Class.forName", String.class, stringClass);

            // -----------------------------------------------------------------
            // 2. Verify the fallback when the context class loader cannot load a class
            // -----------------------------------------------------------------
            ignoreTCLField.setBoolean(null, false);

            // Custom class loader that deliberately fails for java.lang.Integer
            ClassLoader failingLoader = new ClassLoader(Loader_loadClass_10_SBTest.class.getClassLoader()) {
                @Override
                public Class<?> loadClass(String name) throws ClassNotFoundException {
                    if ("java.lang.Integer".equals(name)) {
                        throw new ClassNotFoundException("forced failure for testing");
                    }
                    // delegate to parent for all other classes
                    return super.loadClass(name);
                }
            };
            Thread.currentThread().setContextClassLoader(failingLoader);

            // The method should fall back to Class.forName and still return Integer.class
            Class<?> integerClass = Loader.loadClass("java.lang.Integer");
            assertEquals("Fallback to Class.forName should still load java.lang.Integer", Integer.class, integerClass);

        } finally {
            // Restore original state to avoid side‑effects on other tests
            ignoreTCLField.setBoolean(null, originalIgnoreTCL);
            Thread.currentThread().setContextClassLoader(originalTCL);
        }
    }
}
