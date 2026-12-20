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
        ClassLoader originalTcl = Thread.currentThread().getContextClassLoader();
        Field ignoreTclField = Loader.class.getDeclaredField("ignoreTCL");
        ignoreTclField.setAccessible(true);
        boolean originalIgnore = ignoreTclField.getBoolean(null);

        // A ClassLoader that deliberately fails to load java.util.ArrayList
        ClassLoader failingLoader = new ClassLoader(originalTcl) {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if ("java.util.ArrayList".equals(name)) {
                    throw new ClassNotFoundException("forced failure");
                }
                return super.loadClass(name);
            }
        };

        try {
            // -----------------------------------------------------------------
            // 1) Normal mode (ignoreTCL = false) – Loader should fall back to
            //    Class.forName when the TCL cannot load the class.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(failingLoader);
            ignoreTclField.setBoolean(null, false); // ensure we are not ignoring TCL

            Class<?> clazz = Loader.loadClass("java.util.ArrayList");
            assertEquals("Loader should have loaded java.util.ArrayList via fallback",
                    java.util.ArrayList.class, clazz);

            // -----------------------------------------------------------------
            // 2) Ignoring TCL (ignoreTCL = true) – Loader must call
            //    Class.forName directly, bypassing the failing TCL.
            // -----------------------------------------------------------------
            ignoreTclField.setBoolean(null, true); // now ignore the TCL

            Class<?> clazz2 = Loader.loadClass("java.util.ArrayList");
            assertEquals("When ignoreTCL is true, Loader must still load the class",
                    java.util.ArrayList.class, clazz2);
        } finally {
            // Restore original environment
            Thread.currentThread().setContextClassLoader(originalTcl);
            ignoreTclField.setBoolean(null, originalIgnore);
        }
    }
}
