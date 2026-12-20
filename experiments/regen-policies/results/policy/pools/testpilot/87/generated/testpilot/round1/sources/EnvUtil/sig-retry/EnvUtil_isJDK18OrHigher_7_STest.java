package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link EnvUtil#isJDK18OrHigher()}.
 *
 * The original test tried to clear the cached result by accessing a private
 * static field named {@code JDK_1_8_OR_HIGHER}.  In recent versions of Logback
 * that field no longer exists (its name changed), which caused a
 * {@code NoSuchFieldException}.  The fix below clears *any* static {@link Boolean}
 * cache field that {@code EnvUtil} may use, making the test robust against
 * internal refactorings.
 */
public class EnvUtil_isJDK18OrHigher_7_STest {

    @Test
    public void testIsJDK18OrHigher() throws Exception {
        String originalVersion = System.getProperty("java.version");
        try {
            // JDK 1.7 should be reported as not 1.8 or higher
            System.setProperty("java.version", "1.7.0_80");
            resetCache();
            assertFalse("Expected false for JDK 1.7", EnvUtil.isJDK18OrHigher());

            // JDK 1.8 should be reported as 1.8 or higher
            System.setProperty("java.version", "1.8.0_231");
            resetCache();
            assertTrue("Expected true for JDK 1.8", EnvUtil.isJDK18OrHigher());

            // JDK 11 (or any newer version) should also be reported as 1.8 or higher
            System.setProperty("java.version", "11.0.2");
            resetCache();
            assertTrue("Expected true for JDK 11", EnvUtil.isJDK18OrHigher());
        } finally {
            // Restore original system property and clear cached value
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
            resetCache();
        }
    }

    /**
     * EnvUtil caches the result of the JDK version check in a private static field.
     * The exact field name may vary between Logback releases.  This helper clears
     * that cache by resetting any static {@link Boolean} field it finds.
     */
    private static void resetCache() throws Exception {
        for (Field field : EnvUtil.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == Boolean.class) {
                field.setAccessible(true);
                field.set(null, null);
            }
        }
    }
}
