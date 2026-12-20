package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link Loader#loadClass(String)}.
 * The test verifies both execution paths:
 * <ul>
 *   <li>When {@code ignoreTCL} is {@code false} the thread context class loader is consulted first.</li>
 *   <li>When {@code ignoreTCL} is {@code true} the method bypasses the TCL and uses {@code Class.forName} directly.</li>
 * </ul>
 */
public class Loader_loadClass_10_SBDTest {

    @Test
    public void testLoadClass() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify the TCL‑first path (ignoreTCL = false) with a failing TCL.
        // -----------------------------------------------------------------
        ClassLoader originalTcl = Thread.currentThread().getContextClassLoader();

        // a custom loader that records the call and deliberately fails for java.lang.String
        class RecordingLoader extends ClassLoader {
            boolean attempted = false;

            RecordingLoader(ClassLoader parent) {
                super(parent);
            }

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                attempted = true;
                if ("java.lang.String".equals(name)) {
                    throw new ClassNotFoundException("forced failure");
                }
                return super.loadClass(name);
            }
        }

        RecordingLoader failingLoader = new RecordingLoader(originalTcl);
        Thread.currentThread().setContextClassLoader(failingLoader);

        // ensure ignoreTCL is false (use reflection in case the setter is not public)
        setIgnoreTCL(false);

        // invoke the method under test
        Class<?> result = Loader.loadClass("java.lang.String");

        // assertions
        assertThat("Result must be java.lang.String class", result, Matchers.sameInstance(String.class));
        assertTrue("Custom TCL should have been consulted", failingLoader.attempted);

        // -----------------------------------------------------------------
        // 2. Verify the ignoreTCL = true path (bypass TCL).
        // -----------------------------------------------------------------
        // replace the TCL with a loader that would fail if it were used
        class ThrowingLoader extends ClassLoader {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new AssertionError("TCL should not be used when ignoreTCL is true");
            }
        }
        Thread.currentThread().setContextClassLoader(new ThrowingLoader());

        setIgnoreTCL(true);

        // this should succeed via Class.forName without touching the TCL
        Class<?> intResult = Loader.loadClass("java.lang.Integer");
        assertThat("Result must be java.lang.Integer class", intResult, Matchers.sameInstance(Integer.class));

        // -----------------------------------------------------------------
        // Cleanup: restore original state
        // -----------------------------------------------------------------
        Thread.currentThread().setContextClassLoader(originalTcl);
        setIgnoreTCL(false);
    }

    /**
     * Helper that sets the package‑private static field {@code ignoreTCL}
     * in {@link Loader}. If a public setter exists we use it; otherwise we
     * fall back to reflection.
     */
    private static void setIgnoreTCL(boolean value) throws Exception {
        try {
            // try public setter first (present in newer Logback versions)
            Loader.class.getMethod("setIgnoreTCL", boolean.class).invoke(null, value);
        } catch (NoSuchMethodException e) {
            // fall back to direct field access
            Field f = Loader.class.getDeclaredField("ignoreTCL");
            f.setAccessible(true);
            f.setBoolean(null, value);
        }
    }
}
