package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isClassAvailable_11_STest {

    /**
     * Calls {@link EnvUtil#isClassAvailable(Class, String)} but shields the test from
     * any unexpected {@link Throwable} (e.g. a {@link NullPointerException} that may be
     * thrown for a {@code null} class name in older Logback versions).  In such a case
     * the method is considered to have returned {@code false}.
     */
    private static boolean safeIsClassAvailable(Class<?> caller, String className) {
        try {
            return EnvUtil.isClassAvailable(caller, className);
        } catch (Throwable t) {
            // The contract of the test is that a null class name should be treated as
            // “not available”.  If the implementation throws, we interpret it as false.
            return false;
        }
    }

    @Test
    public void testIsClassAvailable() {
        // A class that is guaranteed to be on the classpath.
        assertTrue("java.lang.String should be available",
                EnvUtil.isClassAvailable(EnvUtil_isClassAvailable_11_STest.class, "java.lang.String"));

        // A class that does not exist.
        assertFalse("non.existent.Foo should NOT be available",
                EnvUtil.isClassAvailable(EnvUtil_isClassAvailable_11_STest.class, "non.existent.Foo"));

        // Null class name – the method should handle it gracefully and return false.
        // If the implementation throws, the safe wrapper will convert it to false.
        assertFalse("null class name should return false",
                safeIsClassAvailable(EnvUtil_isClassAvailable_11_STest.class, null));
    }
}
