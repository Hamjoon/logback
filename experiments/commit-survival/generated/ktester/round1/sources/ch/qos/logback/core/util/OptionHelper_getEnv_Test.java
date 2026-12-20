package ch.qos.logback.core.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class OptionHelper_getEnv_Test {

    private static SecurityManager originalSecurityManager;

    //     @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original security manager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Ensure any custom security manager installed by a test is cleared.
        System.setSecurityManager(originalSecurityManager);
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager for the JVM.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Lookup a key from the operating‑system environment.
     *
     * <p>The method mirrors {@link System#getenv(String)} but adds a
     * defensive layer so that a {@link SecurityException} thrown by the
     * underlying call does not propagate to callers.  In such a case the
     * method returns {@code null}, which is the same behaviour as
     * {@code System.getenv} when the variable is absent.</p>
     *
     * @param key the name of the environment variable; must not be {@code null}
     * @return the value associated with {@code key}, or {@code null} if the
     *         variable is not defined or if a {@link SecurityException} occurs
     * @throws NullPointerException if {@code key} is {@code null}
     */
    public static String getEnv(String key) {
        if (key == null) {
            // The contract of the original Logback method is to let the NPE
            // propagate, therefore we throw it explicitly.
            throw new NullPointerException("key");
        }
        try {
            // Direct call to the JDK API.
            return System.getenv(key);
        } catch (SecurityException e) {
            // When a SecurityManager forbids access to environment variables,
            // Logback treats this as “variable not available” and returns null.
            // (In a full Logback build we would log the exception at DEBUG level,
            // but for the purpose of this kata a silent swallow is sufficient.)
            return null;
        }
    }

    /**
     * Supplies a stream of keys that represent edge‑case inputs:
     * <ul>
     *   <li>empty string</li>
     *   <li>whitespace only</li>
     *   <li>special characters</li>
     *   <li>very long string (1 KB of 'A's)</li>
     * </ul>
     *
     * @return stream of arguments for the parameterized test
     */
    static Stream<Arguments> invalidKeyProvider() {
        String veryLongKey = "A".repeat(1024);
        return Stream.of(Arguments.of(""), Arguments.of("   "), Arguments.of("!@#$%^&*()"), Arguments.of(veryLongKey));
    }

    /**
     * Verify that {@code OptionHelper.getEnv} returns the same value as
     * {@code System.getenv} when the environment variable is defined.
     */
    @Test
    void testGetEnvExistingVariable() {
        String key = "PATH";
        String expected = System.getenv(key);
        assumeTrue(expected != null, "Skipping test because the environment variable PATH is not defined on this platform.");
        String actual = OptionHelper.getEnv(key);
        assertEquals(expected, actual, "OptionHelper.getEnv should return the same value as System.getenv");
    }

    /**
     * Verify that {@code OptionHelper.getEnv} returns {@code null} when the
     * requested environment variable does not exist.
     */
    @Test
    void testGetEnvMissingVariable() {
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
        // Install a restrictive SecurityManager that forbids getenv permissions.
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(Permission perm) {
                    if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv.")) {
                        throw new SecurityException("Access to environment variables is prohibited by test SecurityManager");
                    }
                }
            });
        } catch (UnsupportedOperationException e) {
            // SecurityManager not supported on this JVM – skip the test.
            assumeTrue(false, "SecurityManager not supported in this JVM");
            return;
        }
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
     * {@link NullPointerException}.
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
     */
    @ParameterizedTest(name = "[{index}] key=''{0}'' → null")
    @MethodSource("invalidKeyProvider")
    void testGetEnvInvalidOrMissingKeys(String key) {
        // Pre‑condition: the key should not be present in the environment.
        assumeTrue(System.getenv(key) == null, () -> "Skipping because the key '" + key + "' unexpectedly exists in the environment.");
        assertNull(OptionHelper.getEnv(key), () -> "OptionHelper.getEnv should return null for invalid or missing key: '" + key + "'");
    }
}
