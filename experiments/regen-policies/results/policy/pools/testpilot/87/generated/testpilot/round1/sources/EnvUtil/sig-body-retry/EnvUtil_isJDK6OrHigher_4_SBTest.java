package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests {@link EnvUtil#isJDK6OrHigher()} by temporarily overriding the
 * internal JDK version field. The test does not rely on a hard‑coded
 * field name – it discovers the static {@code int} field that holds the
 * JDK version at runtime, which makes the test robust against
 * implementation changes (e.g. renaming the field).
 */
public class EnvUtil_isJDK6OrHigher_4_SBTest {

    @Test
    public void testIsJDK6OrHigher() throws Exception {
        // -----------------------------------------------------------------
        // Locate the private static int field that stores the computed JDK
        // version.  In current Logback releases this field is called
        // JDK_VERSION, but we deliberately search for it to avoid a
        // NoSuchFieldException if the name ever changes.
        // -----------------------------------------------------------------
        Field jdkVersionField = null;
        for (Field f : EnvUtil.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())
                    && f.getType() == int.class) {
                f.setAccessible(true);
                jdkVersionField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the JDK version field in EnvUtil", jdkVersionField);

        // Remember the original value so we can restore it after the test.
        int originalVersion = (int) jdkVersionField.get(null);

        try {
            // -------------------------------------------------------------
            // Simulate a JDK version lower than 6 and verify the method
            // returns false.
            // -------------------------------------------------------------
            jdkVersionField.setInt(null, 5);
            assertFalse(
                    "EnvUtil.isJDK6OrHigher() should be false for JDK 5",
                    EnvUtil.isJDK6OrHigher());

            // -------------------------------------------------------------
            // Simulate exactly JDK 6 and verify the method returns true.
            // -------------------------------------------------------------
            jdkVersionField.setInt(null, 6);
            assertTrue(
                    "EnvUtil.isJDK6OrHigher() should be true for JDK 6",
                    EnvUtil.isJDK6OrHigher());

            // -------------------------------------------------------------
            // Simulate a higher JDK version (e.g., 11) and verify the
            // method still returns true.
            // -------------------------------------------------------------
            jdkVersionField.setInt(null, 11);
            assertTrue(
                    "EnvUtil.isJDK6OrHigher() should be true for JDK 11",
                    EnvUtil.isJDK6OrHigher());
        } finally {
            // -----------------------------------------------------------------
            // Restore the original JDK version to avoid side‑effects on other
            // tests that might run in the same JVM.
            // -----------------------------------------------------------------
            jdkVersionField.setInt(null, originalVersion);
        }
    }
}
