package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Loader#loadClass(String)}.
 *
 * The test verifies two important execution paths:
 * <ul>
 *   <li>When the thread‑context class loader (TCL) is {@code null},
 *       {@code Loader.loadClass} must fall back to {@code Class.forName}.</li>
 *   <li>When {@code Loader.ignoreTCL} is {@code true}, the method must
 *       bypass the TCL entirely and use {@code Class.forName} directly.</li>
 * </ul>
 *
 * Both scenarios are exercised in a single {@code @Test} method as required.
 */
public class Loader_loadClass_10_SBTest {

    @Test
    public void testLoadClass() throws Exception {
        // Preserve the original context class loader so we can restore it later.
        ClassLoader originalTCL = Thread.currentThread().getContextClassLoader();

        // Access the private static field 'ignoreTCL' via reflection.
        Field ignoreTCLField = Loader.class.getDeclaredField("ignoreTCL");
        ignoreTCLField.setAccessible(true);

        try {
            // -----------------------------------------------------------------
            // 1) TCL is null → Loader should fall back to Class.forName().
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);
            ignoreTCLField.setBoolean(null, false); // ensure we are NOT ignoring TCL

            Class<?> stringClass = Loader.loadClass("java.lang.String");
            assertEquals("Loader should return java.lang.String via fallback", String.class, stringClass);

            // -----------------------------------------------------------------
            // 2) ignoreTCL == true → Loader must use Class.forName() even if TCL misbehaves.
            // -----------------------------------------------------------------
            ignoreTCLField.setBoolean(null, true); // force ignoreTCL

            // Install a TCL that throws if its loadClass method is invoked.
            ClassLoader throwingTCL = new ClassLoader() {
                @Override
                public Class<?> loadClass(String name) throws ClassNotFoundException {
                    throw new ClassNotFoundException("TCL should not be consulted when ignoreTCL is true");
                }
            };
            Thread.currentThread().setContextClassLoader(throwingTCL);

            Class<?> integerClass = Loader.loadClass("java.lang.Integer");
            assertEquals("When ignoreTCL is true, Loader must return java.lang.Integer via Class.forName",
                         Integer.class, integerClass);
        } finally {
            // Restore original state to avoid side‑effects on other tests.
            Thread.currentThread().setContextClassLoader(originalTCL);
            ignoreTCLField.setBoolean(null, false); // reset to default behaviour
        }
    }
}
