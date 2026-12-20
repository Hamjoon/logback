package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link EnvUtil#isJDK16OrHigher()}.
 *
 * <p>
 * The original implementation caches the result in a private static final field
 * {@code JDK_16_OR_HIGHER}.  In newer Logback releases this field exists, but in
 * older releases it does not.  The test therefore works in two ways:
 *
 * <ul>
 *   <li>If the field is present we temporarily overwrite it (removing the
 *       {@code final} modifier via reflection) and verify that the public
 *       method returns the overwritten value.</li>
 *   <li>If the field is absent we fall back to checking that the method returns
 *       the correct value for the JDK on which the test is executed.</li>
 * </ul>
 *
 * This makes the test robust across Logback versions while still exercising
 * the caching behaviour when possible.
 * </p>
 */
public class EnvUtil_isJDK16OrHigher_6_SBTest {

    @Test
    public void testIsJDK16OrHigher() throws Exception {
        // Try to locate the cached field.  It may not exist in older Logback versions.
        Field cachedField;
        try {
            cachedField = EnvUtil.class.getDeclaredField("JDK_16_OR_HIGHER");
        } catch (NoSuchFieldException nsfe) {
            // No cached field – simply verify that the method reflects the real JDK version.
            boolean expected = isCurrentJDKAtLeast(16);
            assertEquals("EnvUtil.isJDK16OrHigher() should match the actual JDK version",
                         expected, EnvUtil.isJDK16OrHigher());
            return; // test finished
        }

        // The field exists – we can manipulate it.
        cachedField.setAccessible(true);

        // Remove the 'final' modifier so we can change the value.
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(cachedField,
                cachedField.getModifiers() & ~Modifier.FINAL);

        // Preserve the original value to restore it later.
        boolean originalValue = (boolean) cachedField.get(null);

        try {
            // Force the cached value to true and verify the public method returns true.
            cachedField.setBoolean(null, true);
            assertTrue("EnvUtil.isJDK16OrHigher() should return true when the cached field is true",
                       EnvUtil.isJDK16OrHigher());

            // Force the cached value to false and verify the public method returns false.
            cachedField.setBoolean(null, false);
            assertFalse("EnvUtil.isJDK16OrHigher() should return false when the cached field is false",
                        EnvUtil.isJDK16OrHigher());
        } finally {
            // Restore the original cached value to avoid side‑effects for other tests.
            cachedField.setBoolean(null, originalValue);
        }
    }

    /**
     * Determines whether the currently running JDK version is at least the supplied major version.
     *
     * @param requiredMajor the major version to compare against (e.g. 16)
     * @return {@code true} if the current JDK version is {@code requiredMajor} or higher
     */
    private static boolean isCurrentJDKAtLeast(int requiredMajor) {
        String version = System.getProperty("java.version");
        // Versions prior to Java 9 start with "1.", e.g. "1.8.0_292"
        if (version.startsWith("1.")) {
            // Extract the second component: "1.8" -> 8
            int dot = version.indexOf('.', 2);
            String majorStr = (dot > 0) ? version.substring(2, dot) : version.substring(2);
            try {
                int major = Integer.parseInt(majorStr);
                return major >= requiredMajor;
            } catch (NumberFormatException e) {
                // Fallback to false if parsing fails
                return false;
            }
        } else {
            // Java 9 and later use the plain major version, e.g. "16.0.2"
            int dot = version.indexOf('.');
            String majorStr = (dot > 0) ? version.substring(0, dot) : version;
            try {
                int major = Integer.parseInt(majorStr);
                return major >= requiredMajor;
            } catch (NumberFormatException e) {
                return false;
            }
        }
    }
}
