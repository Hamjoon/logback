package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link EnvUtilForTests#isGithubAction()}.
 */
public class EnvUtilForTests_isGithubAction_1_STest {

    @Test
    public void testIsGithubAction() throws Exception {
        // Ensure the variable is absent – expect false
        clearEnv("GITHUB_ACTIONS");
        assertFalse("When GITHUB_ACTIONS is not defined, isGithubAction() should return false",
                EnvUtilForTests.isGithubAction());

        // Define it as "true" – expect true
        setEnv("GITHUB_ACTIONS", "true");
        assertTrue("When GITHUB_ACTIONS='true', isGithubAction() should return true",
                EnvUtilForTests.isGithubAction());

        // Define it as "false" – expect false
        setEnv("GITHUB_ACTIONS", "false");
        assertFalse("When GITHUB_ACTIONS='false', isGithubAction() should return false",
                EnvUtilForTests.isGithubAction());

        // Clean up
        clearEnv("GITHUB_ACTIONS");
    }

    /**
     * Sets an environment variable for the current JVM using reflection.
     */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        // Get the environment map
        Map<String, String> env = System.getenv();

        // The map returned by System.getenv() is an unmodifiable wrapper.
        // We need to get the underlying modifiable map.
        Class<?> envClass = env.getClass();

        if (envClass.getName().equals("java.util.Collections$UnmodifiableMap")) {
            // For Oracle/OpenJDK
            Field mField = envClass.getDeclaredField("m");
            mField.setAccessible(true);
            Object obj = mField.get(env);
            Map<String, String> modifiableEnv = (Map<String, String>) obj;
            modifiableEnv.put(key, value);
        } else {
            // For other JDK implementations (e.g., Windows case‑insensitive map)
            Class<?> processEnvClass = Class.forName("java.lang.ProcessEnvironment");
            try {
                Field theCaseInsensitiveEnvironment = processEnvClass.getDeclaredField("theCaseInsensitiveEnvironment");
                theCaseInsensitiveEnvironment.setAccessible(true);
                Map<String, String> ciEnv = (Map<String, String>) theCaseInsensitiveEnvironment.get(null);
                ciEnv.put(key, value);
            } catch (NoSuchFieldException ignored) {
                // Fallback – try the regular environment map
                Field theEnvironment = processEnvClass.getDeclaredField("theEnvironment");
                theEnvironment.setAccessible(true);
                Map<String, String> envMap = (Map<String, String>) theEnvironment.get(null);
                envMap.put(key, value);
            }
        }
    }

    /**
     * Removes an environment variable for the current JVM using reflection.
     */
    @SuppressWarnings("unchecked")
    private static void clearEnv(String key) throws Exception {
        Map<String, String> env = System.getenv();
        Class<?> envClass = env.getClass();

        if (envClass.getName().equals("java.util.Collections$UnmodifiableMap")) {
            Field mField = envClass.getDeclaredField("m");
            mField.setAccessible(true);
            Object obj = mField.get(env);
            Map<String, String> modifiableEnv = (Map<String, String>) obj;
            modifiableEnv.remove(key);
        } else {
            Class<?> processEnvClass = Class.forName("java.lang.ProcessEnvironment");
            try {
                Field theCaseInsensitiveEnvironment = processEnvClass.getDeclaredField("theCaseInsensitiveEnvironment");
                theCaseInsensitiveEnvironment.setAccessible(true);
                Map<String, String> ciEnv = (Map<String, String>) theCaseInsensitiveEnvironment.get(null);
                ciEnv.remove(key);
            } catch (NoSuchFieldException ignored) {
                Field theEnvironment = processEnvClass.getDeclaredField("theEnvironment");
                theEnvironment.setAccessible(true);
                Map<String, String> envMap = (Map<String, String>) theEnvironment.get(null);
                envMap.remove(key);
            }
        }
    }
}
