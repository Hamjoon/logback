package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assumptions.*;

class OptionHelper_getEnv_Test {

    private static SecurityManager originalSecurityManager;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original security manager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure any custom security manager installed by a test is cleared.
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager for the JVM.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Supplies a stream of keys that represent edge‑case inputs:
     * <ul>
     *   <li>empty string</li>
     *   <li>whitespace only</li>
     *   <li>special characters</li>
     *   <li>very long string (several hundred characters)</li>
     * </ul>
     *
     * @return stream of keys
     */
    static Stream<Arguments> invalidKeyProvider() {
        // 1 KB of 'A's – far beyond any realistic env name
        String veryLongKey = "A".repeat(1024);
        return Stream.of(// empty string
        Arguments.of(""), // whitespace only
        Arguments.of("   "), // special characters
        Arguments.of("!@#$%^&*()"), // very long key
        Arguments.of(veryLongKey));
    }

    /**
     * Verify that {@code OptionHelper.getEnv} returns the same value as
     * {@code System.getenv} when the environment variable is defined.
     */
    @Test
    void testGetEnvExistingVariable() {
        // Choose a variable that is almost always defined on typical OSes.
        // If it is not defined on the current platform the test is skipped.
        String key = "PATH";
        String expected = System.getenv(key);
        Assumptions.assumeTrue(expected != null, "Skipping test because the environment variable PATH is not defined on this platform.");
        String actual = OptionHelper.getEnv(key);
        assertEquals(expected, actual, "OptionHelper.getEnv should return the same value as System.getenv");
    }

    /**
     * Verify that {@code OptionHelper.getEnv} returns {@code null} when the
     * requested environment variable does not exist.
     */
    @Test
    void testGetEnvMissingVariable() {
        // Choose a key that is highly unlikely to exist.
        String key = "THIS_ENV_VAR_SHOULD_NOT_EXIST_12345";
        assertNull(System.getenv(key), "Pre‑condition: the environment variable must be absent.");
        assertNull(OptionHelper.getEnv(key), "OptionHelper.getEnv should return null for missing variables.");
    }

    /**
     * Verify that a {@link SecurityException} thrown by {@code System.getenv}
     * is caught and results in {@code null} being returned.
     */
    @Test
    void testGetEnvSecurityException() {
        // Install a restrictive SecurityManager that denies all getenv permissions.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything except getenv permissions.
                if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv.")) {
                    throw new SecurityException("Access to environment variables is prohibited by test SecurityManager");
                }
                // No‑op for other permissions.
            }
        });
        try {
            String result = OptionHelper.getEnv("ANY_KEY");
            assertNull(result, "When a SecurityException occurs, getEnv should return null.");
        } finally {
            // Ensure the original security manager is restored even if the test fails.
            System.setSecurityManager(originalSecurityManager);
        }
    }

    /**
     * Verify that passing {@code null} as the key propagates a
     * {@link NullPointerException}. {@code OptionHelper#getEnv} does not catch
     * the exception, so the caller sees it.
     */
    @Test
    void testGetEnvNullKey() {
        assertThrows(NullPointerException.class, () -> OptionHelper.getEnv(null), "Passing a null key should result in NullPointerException");
    }

    /**
     * Parameterized test for a collection of keys that are syntactically
     * invalid or highly unlikely to exist. In all those cases
     * {@code System.getenv} returns {@code null}, and the method under test
     * should forward that result unchanged.
     *
     * @param key the environment variable name to query
     */
    @ParameterizedTest(name = "[{index}] key=''{0}'' → null")
    @MethodSource("invalidKeyProvider")
    void testGetEnvInvalidOrMissingKeys(String key) {
        // Pre‑condition: the key should not be present in the environment.
        // If it is present (unlikely for the supplied keys) we skip the test.
        assumeTrue(System.getenv(key) == null, () -> "Skipping because the key '" + key + "' unexpectedly exists in the environment.");
        assertNull(OptionHelper.getEnv(key), () -> "OptionHelper.getEnv should return null for invalid or missing key: '" + key + "'");
    }
}
