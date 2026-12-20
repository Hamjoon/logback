package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link EnvUtil#isJDK5()}.
 *
 * The implementation of {@code EnvUtil.isJDK5()} depends on a static
 * integer field that holds the detected JDK version.  By using reflection
 * we can temporarily change that field to simulate different runtime
 * environments and verify the method's behaviour.
 */
public class EnvUtil_isJDK5_3_SBTest {

    @Test
    public void testIsJDK5() throws Exception {
        // Locate the static field that stores the JDK version.
        Field versionField = EnvUtil.class.getDeclaredField("JDK_VERSION");
        versionField.setAccessible(true);

        // Remove the final modifier so we can change the value.
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(versionField, versionField.getModifiers() & ~Modifier.FINAL);

        // Preserve the original value so we can restore it after the test.
        int originalVersion = (int) versionField.get(null);

        try {
            // Simulate a JDK 5 (or higher) environment.
            versionField.setInt(null, 5);
            assertTrue("isJDK5() should return true for JDK version 5", EnvUtil.isJDK5());

            // Simulate a JDK 4 environment (i.e., older than JDK 5).
            versionField.setInt(null, 4);
            assertFalse("isJDK5() should return false for JDK version 4", EnvUtil.isJDK5());

            // Simulate a newer JDK (e.g., 8) – should still be true.
            versionField.setInt(null, 8);
            assertTrue("isJDK5() should return true for JDK version 8", EnvUtil.isJDK5());
        } finally {
            // Restore the original JDK version to avoid side‑effects on other tests.
            versionField.setInt(null, originalVersion);
        }
    }
}
