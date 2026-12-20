package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link EnvUtil#isJDK5()}.
 *
 * The implementation of {@code EnvUtil.isJDK5()} depends on a static
 * integer field that holds the detected JDK version.  By using reflection
 * we temporarily change that field to simulate different runtime
 * environments and verify the method's behaviour.
 *
 * The test is defensive: it first tries to locate a field named
 * {@code JDK_VERSION}.  If that field does not exist (different Logback
 * versions), it falls back to the first static {@code int} field it can
 * find.  This makes the test work across Logback releases.
 */
public class EnvUtil_isJDK5_3_SBTest {

    @Test
    public void testIsJDK5() throws Exception {
        // -----------------------------------------------------------------
        // Locate the static integer field that stores the JDK version.
        // -----------------------------------------------------------------
        Field versionField;
        try {
            versionField = EnvUtil.class.getDeclaredField("JDK_VERSION");
        } catch (NoSuchFieldException e) {
            // Older / newer Logback versions may use a different name.
            versionField = null;
            for (Field f : EnvUtil.class.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())
                        && f.getType() == int.class) {
                    versionField = f;
                    break;
                }
            }
            if (versionField == null) {
                fail("Unable to locate the JDK version field in EnvUtil");
                return; // never reached
            }
        }

        versionField.setAccessible(true);

        // -----------------------------------------------------------------
        // Remove the {@code final} modifier so the value can be changed.
        // -----------------------------------------------------------------
        try {
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(versionField,
                    versionField.getModifiers() & ~Modifier.FINAL);
        } catch (NoSuchFieldException ignored) {
            // In recent JDKs the "modifiers" field may be absent.
            // The call to setInt() below will still work for most
            // JDKs when the field is made accessible.
        }

        // Preserve the original value to avoid side‑effects on other tests.
        int originalVersion = (int) versionField.get(null);

        try {
            // -------------------------------------------------------------
            // Simulate a JDK 5 environment – should return true.
            // -------------------------------------------------------------
            versionField.setInt(null, 5);
            assertTrue("isJDK5() should return true for JDK version 5",
                    EnvUtil.isJDK5());

            // -------------------------------------------------------------
            // Simulate a JDK 4 environment – should return false.
            // -------------------------------------------------------------
            versionField.setInt(null, 4);
            assertFalse("isJDK5() should return false for JDK version 4",
                    EnvUtil.isJDK5());

            // -------------------------------------------------------------
            // Simulate a newer JDK (e.g., 8) – should still return true.
            // -------------------------------------------------------------
            versionField.setInt(null, 8);
            assertTrue("isJDK5() should return true for JDK version 8",
                    EnvUtil.isJDK5());
        } finally {
            // Restore the original JDK version.
            versionField.setInt(null, originalVersion);
        }
    }
}
