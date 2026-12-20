package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link EnvUtilForTests#isGithubAction()}.
 *
 * The test manipulates the process environment via reflection so that we can
 * verify the behaviour when the {@code GITHUB_ACTIONS} variable is present,
 * absent or set to a falsy value.
 */
public class EnvUtilForTests_isGithubAction_1_STest {

    @Test
    public void testIsGithubAction() throws Exception {
        // Preserve the original environment so we can restore it after the test.
        Map<String, String> originalEnv = new HashMap<>(System.getenv());

        try {
            // 1. Variable present with a truthy value → should be true.
            setEnv("GITHUB_ACTIONS", "true");
            assertTrue("Expected isGithubAction() to be true when GITHUB_ACTIONS='true'",
                    EnvUtilForTests.isGithubAction());

            // 2. Variable present with a falsy value → should be false.
            setEnv("GITHUB_ACTIONS", "false");
            assertFalse("Expected isGithubAction() to be false when GITHUB_ACTIONS='false'",
                    EnvUtilForTests.isGithubAction());

            // 3. Variable removed → should be false.
            setEnv("GITHUB_ACTIONS", null);
            assertFalse("Expected isGithubAction() to be false when GITHUB_ACTIONS is absent",
                    EnvUtilForTests.isGithubAction());
        } finally {
            // Restore the original environment regardless of test outcome.
            setEnvMap(originalEnv);
        }
    }

    /**
     * Sets or removes a single environment variable.
     *
     * @param key   the variable name
     * @param value the variable value; if {@code null} the variable is removed
     */
    private static void setEnv(String key, String value) throws Exception {
        Map<String, String> env = new HashMap<>(System.getenv());
        if (value == null) {
            env.remove(key);
        } else {
            env.put(key, value);
        }
        setEnvMap(env);
    }

    /**
     * Replaces the whole environment map with the supplied one.
     *
     * @param newEnv the new environment map
     */
    @SuppressWarnings("unchecked")
    private static void setEnvMap(Map<String, String> newEnv) throws Exception {
        // The environment map is stored in a private static field inside the
        // ProcessEnvironment class (for Oracle/OpenJDK) or inside the
        // java.lang.ProcessEnvironment$Variable/Value classes on Windows.
        // The following reflection works for both major implementations.

        // 1. Update the unmodifiable map returned by System.getenv()
        Class<?> processEnvironmentClass = Class.forName("java.lang.ProcessEnvironment");
        try {
            // For the typical Unix-like implementation
            Field theUnmodifiableEnvironment = processEnvironmentClass.getDeclaredField("theUnmodifiableEnvironment");
            theUnmodifiableEnvironment.setAccessible(true);
            Map<String, String> unmodifiableEnv = (Map<String, String>) theUnmodifiableEnvironment.get(null);
            Field m = unmodifiableEnv.getClass().getDeclaredField("m");
            m.setAccessible(true);
            ((Map<String, String>) m.get(unmodifiableEnv)).clear();
            ((Map<String, String>) m.get(unmodifiableEnv)).putAll(newEnv);
        } catch (NoSuchFieldException ignored) {
            // For Windows implementation the field name differs
            Field theCaseInsensitiveEnvironment = processEnvironmentClass.getDeclaredField("theCaseInsensitiveEnvironment");
            theCaseInsensitiveEnvironment.setAccessible(true);
            Map<String, String> ciEnv = (Map<String, String>) theCaseInsensitiveEnvironment.get(null);
            ciEnv.clear();
            ciEnv.putAll(newEnv);
        }

        // 2. Also update the internal cache used by System.getenv() on newer JDKs
        // (Java 9+). The cache is stored in the class java.util.Collections$UnmodifiableMap.
        Field envField = System.getenv().getClass().getDeclaredField("m");
        envField.setAccessible(true);
        Map<String, String> env = (Map<String, String>) envField.get(System.getenv());
        env.clear();
        env.putAll(newEnv);
    }
}
