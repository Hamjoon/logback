package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Loader#loadClass(String)}.
 * The test verifies both the normal path (using the thread‑context class loader)
 * and the {@code ignoreTCL} shortcut (directly using {@code Class.forName}).
 */
public class Loader_loadClass_10_SBDTest {

    @Test
    public void testLoadClass() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare: remember original state so we can restore it later.
        // -----------------------------------------------------------------
        final ClassLoader originalTcl = Thread.currentThread().getContextClassLoader();

        // Access the private static field 'ignoreTCL' in Loader.
        Field ignoreTclField = Loader.class.getDeclaredField("ignoreTCL");
        ignoreTclField.setAccessible(true);
        // Remember its original value.
        final boolean originalIgnoreTcl = ignoreTclField.getBoolean(null);

        // -----------------------------------------------------------------
        // 2. Create a ClassLoader that deliberately fails to load a specific class.
        // -----------------------------------------------------------------
        final String targetClassName = "java.util.ArrayList";
        ClassLoader failingLoader = new ClassLoader(originalTcl) {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if (targetClassName.equals(name)) {
                    throw new ClassNotFoundException("forced failure");
                }
                // delegate to parent for everything else
                return super.loadClass(name);
            }
        };

        // -----------------------------------------------------------------
        // 3. Scenario A – ignoreTCL = false (default). The loader should fall back
        //    to Class.forName after the TCL fails.
        // -----------------------------------------------------------------
        ignoreTclField.setBoolean(null, false);
        Thread.currentThread().setContextClassLoader(failingLoader);

        Class<?> clazzA = Loader.loadClass(targetClassName);
        assertEquals("Loader should have fallen back to Class.forName",
                java.util.ArrayList.class, clazzA);

        // -----------------------------------------------------------------
        // 4. Scenario B – ignoreTCL = true. The method must bypass the TCL and
        //    succeed directly via Class.forName, even though the TCL would fail.
        // -----------------------------------------------------------------
        ignoreTclField.setBoolean(null, true);
        // (TCL is still the failing loader, but it must be ignored.)
        Class<?> clazzB = Loader.loadClass(targetClassName);
        assertEquals("When ignoreTCL is true, Loader must use Class.forName",
                java.util.ArrayList.class, clazzB);

        // -----------------------------------------------------------------
        // 5. Clean‑up: restore original state to avoid side effects for other tests.
        // -----------------------------------------------------------------
        Thread.currentThread().setContextClassLoader(originalTcl);
        ignoreTclField.setBoolean(null, originalIgnoreTcl);
    }
}
