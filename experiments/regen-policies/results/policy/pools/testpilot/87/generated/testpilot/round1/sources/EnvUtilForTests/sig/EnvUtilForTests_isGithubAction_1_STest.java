package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link EnvUtilForTests#isGithubAction()}.
 *
 * The method is expected to return {@code true} when the environment variable
 * {@code GITHUB_ACTIONS} is set to {@code "true"} (case‑insensitive) and {@code false}
 * otherwise.  The test temporarily mutates the process environment using reflection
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
     * Mutates the process environment map.  Passing {@code null} removes the key.
     *
     * @param key   the environment variable name
     * @param value the value to set, or {@code null} to delete the entry
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // The internal map that backs System.getenv()
        Class<?> processEnvironmentClass = Class.forName("java.lang.ProcessEnvironment");
        Field theUnmodifiableEnvironmentField = null;
        Map<String, String> env = System.getenv();

        // For Java 9+ the internal implementation changed; we fall back to the
        // unmodifiable map's underlying modifiable map via reflection.
        try {
            theUnmodifiableEnvironmentField = processEnvironmentClass.getDeclaredField("theUnmodifiableEnvironment");
            theUnmodifiableEnvironmentField.setAccessible(true);
            Map<String, String> modifiableEnv = (Map<String, String>) theUnmodifiableEnvironmentField.get(null);
            if (value == null) {
                modifiableEnv.remove(key);
            } else {
                modifiableEnv.put(key, value);
            }
        } catch (NoSuchFieldException e) {
            // For older JDKs or alternative implementations.
            Field m = env.getClass().getDeclaredField("m");
            m.setAccessible(true);
            Map<String, String> modifiableEnv = (Map<String, String>) m.get(env);
            if (value == null) {
                modifiableEnv.remove(key);
            } else {
                modifiableEnv.put(key, value);
            }
        }
    }
}
