package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link EnvUtilForTests#isGithubAction()}.
 *
 * The method is expected to return {@code true} when the environment variable
 * {@code GITHUB_ACTIONS} is set to {@code "true"} (case‑insensitive) and {@code false}
 * otherwise. The test temporarily mutates the process environment using reflection
 * (a technique commonly used in unit tests) and restores the original state after
 * execution.
 */
public class EnvUtilForTests_isGithubAction_1_STest {

    @Test
    public void testIsGithubAction() throws Exception {
        // Preserve original value (if any) so we can restore it later.
        String original = System.getenv("GITHUB_ACTIONS");

        try {
            // 1. Variable not present → should be false.
            setEnv("GITHUB_ACTIONS", null);
            assertFalse("Expected false when GITHUB_ACTIONS is absent", EnvUtilForTests.isGithubAction());

            // 2. Variable set to "false" → should be false.
            setEnv("GITHUB_ACTIONS", "false");
            assertFalse("Expected false when GITHUB_ACTIONS='false'", EnvUtilForTests.isGithubAction());

            // 3. Variable set to "TRUE" (different case) → should be true.
            setEnv("GITHUB_ACTIONS", "TRUE");
            assertTrue("Expected true when GITHUB_ACTIONS='TRUE'", EnvUtilForTests.isGithubAction());

            // 4. Variable set to any non‑empty value other than "true" → should be false.
            setEnv("GITHUB_ACTIONS", "yes");
            assertFalse("Expected false when GITHUB_ACTIONS='yes'", EnvUtilForTests.isGithubAction());
        } finally {
            // Restore original environment state.
            setEnv("GITHUB_ACTIONS", original);
        }
    }

    /**
     * Mutates the process environment map. Passing {@code null} removes the key.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to delete the entry
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // The map returned by System.getenv()
        Map<String, String> env = System.getenv();

        // -----------------------------------------------------------------
        // Java 9+ – System.getenv() returns an unmodifiable map that wraps a
        // mutable map stored in a private field named "m".  We access that field
        // and modify the underlying map.
        // -----------------------------------------------------------------
        try {
            Field m = env.getClass().getDeclaredField("m");
            m.setAccessible(true);
            Map<String, String> modifiable = (Map<String, String>) m.get(env);
            if (value == null) {
                modifiable.remove(key);
            } else {
                modifiable.put(key, value);
            }
            return;
        } catch (NoSuchFieldException ignored) {
            // Not the Collections$UnmodifiableMap implementation – fall through.
        }

        // -----------------------------------------------------------------
        // Java 8 – the backing map lives in java.lang.ProcessEnvironment.
        // We modify both the case‑sensitive and case‑insensitive maps.
        // -----------------------------------------------------------------
        try {
            Class<?> pe = Class.forName("java.lang.ProcessEnvironment");

            Field theEnvironment = pe.getDeclaredField("theEnvironment");
            theEnvironment.setAccessible(true);
            Map<String, String> modifiable = (Map<String, String>) theEnvironment.get(null);
            if (value == null) {
                modifiable.remove(key);
            } else {
                modifiable.put(key, value);
            }

            // Windows also keeps a case‑insensitive view.
            try {
                Field theCaseInsensitive = pe.getDeclaredField("theCaseInsensitiveEnvironment");
                theCaseInsensitive.setAccessible(true);
                Map<String, String> ciEnv = (Map<String, String>) theCaseInsensitive.get(null);
                if (value == null) {
                    ciEnv.remove(key);
                } else {
                    ciEnv.put(key, value);
                }
            } catch (NoSuchFieldException ignored2) {
                // Not on Windows – ignore.
            }
            return;
        } catch (ClassNotFoundException | NoSuchFieldException ignored) {
            // Not a Java 8 ProcessEnvironment – fall through.
        }

        // -----------------------------------------------------------------
        // Fallback – try to modify the map directly (may throw
        // UnsupportedOperationException on some JDKs).
        // -----------------------------------------------------------------
        try {
            if (value == null) {
                env.remove(key);
            } else {
                env.put(key, value);
            }
        } catch (UnsupportedOperationException ignored) {
            // If we cannot modify the map, there is nothing we can do.
        }
    }
}
