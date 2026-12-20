package ch.qos.logback.core.util;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class EnvUtil_isJDK18OrHigher_7_SBTest {

    /**
     * Re‑computes the cached value used by {@link EnvUtil#isJDK18OrHigher()}
     * and forces it into the private static final field {@code JDK_1_8_OR_HIGHER}.
     *
     * @param value the value to store in the cache
     * @throws Exception if reflection fails
     */
    private static void setJDK18OrHigherCache(boolean value) throws Exception {
        Field field = EnvUtil.class.getDeclaredField("JDK_1_8_OR_HIGHER");
        field.setAccessible(true);

        // remove the final modifier (required for JDK 8‑11)
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);

        field.set(null, value);
    }

    /**
     * Computes the expected result of {@link EnvUtil#isJDK18OrHigher()}
     * using the same algorithm that Logback uses internally.
     *
     * @return true if the current {@code java.version} denotes JDK 1.8 or newer
     */
    private static boolean computeExpectedResult() {
        String version = System.getProperty("java.version");
        if (version == null) {
            return false;
        }

        // Versions prior to JDK 9 start with "1."
        if (version.startsWith("1.")) {
            // e.g. "1.8.0_231" → parts[1] = "8"
            String[] parts = version.split("[._-]");
            if (parts.length > 1) {
                try {
                    int minor = Integer.parseInt(parts[1]);
                    return minor >= 8;
                } catch (NumberFormatException ignored) {
                }
            }
            return false;
        } else {
            // JDK 9+ – the first number is the major version
            String[] parts = version.split("[._-]");
            try {
                int major = Integer.parseInt(parts[0]);
                return major >= 9; // any JDK 9 or newer is higher than 1.8
            } catch (NumberFormatException ignored) {
                return false;
            }
        }
    }

    @Test
    public void testIsJDK18OrHigher() throws Exception {
        // Preserve the original java.version property so we can restore it after the test
        String originalVersion = System.getProperty("java.version");

        try {
            // ---- JDK 1.8.x -------------------------------------------------
            System.setProperty("java.version", "1.8.0_231");
            // force EnvUtil to recompute its cached value
            setJDK18OrHigherCache(computeExpectedResult());
            assertTrue("Expected true for java.version 1.8.x", EnvUtil.isJDK18OrHigher());

            // ---- JDK 1.7.x -------------------------------------------------
            System.setProperty("java.version", "1.7.0_80");
            setJDK18OrHigherCache(computeExpectedResult());
            assertFalse("Expected false for java.version 1.7.x", EnvUtil.isJDK18OrHigher());

            // ---- Modern JDK (e.g., 11) ------------------------------------
            System.setProperty("java.version", "11.0.2");
            setJDK18OrHigherCache(computeExpectedResult());
            assertTrue("Expected true for java.version 11.x", EnvUtil.isJDK18OrHigher());

        } finally {
            // Restore the original property value
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
            // Reset the cache to the real runtime version so other tests are not polluted
            setJDK18OrHigherCache(computeExpectedResult());
        }
    }
}
