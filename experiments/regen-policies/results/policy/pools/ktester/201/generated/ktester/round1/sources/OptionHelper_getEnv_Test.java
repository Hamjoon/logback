package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;

class OptionHelper_getEnv_Test {

    private static SecurityManager originalSecurityManager;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original security manager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure that any custom security manager set by a test is cleared.
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager for the JVM.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Verify that a known environment variable is returned correctly.
     */
    @Test
    void getEnv_existingVariable_returnsValue() {
        // "PATH" is a common environment variable on most platforms.
        String key = "PATH";
        String expected = System.getenv(key);
        // If the platform does not define PATH, skip the test rather than fail.
        Assumptions.assumeTrue(expected != null, "Environment variable PATH is not defined on this platform.");
        String actual = OptionHelper.getEnv(key);
        assertEquals(expected, actual, "OptionHelper.getEnv should return the same value as System.getenv");
    }

    /**
     * Verify that a non‑existent environment variable yields {@code null}.
     */
    @Test
    void getEnv_missingVariable_returnsNull() {
        String key = "THIS_ENV_VAR_SHOULD_NOT_EXIST_12345";
        assertNull(System.getenv(key), "Pre‑condition failed: the test key should not be present in the environment.");
        String actual = OptionHelper.getEnv(key);
        assertNull(actual, "OptionHelper.getEnv should return null for an undefined environment variable");
    }

    /**
     * Verify that a {@link SecurityException} thrown by {@code System.getenv}
     * is caught and results in {@code null} being returned.
     */
    @Test
    void getEnv_securityException_returnsNull() {
        // Install a SecurityManager that denies access to getenv.
        SecurityManager restrictiveManager = new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Disallow getenv calls.
                if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv")) {
                    throw new SecurityException("Access to environment variables is prohibited by test SecurityManager");
                }
                // Allow everything else.
            }
        };
        System.setSecurityManager(restrictiveManager);
        try {
            String result = OptionHelper.getEnv("ANY_KEY");
            assertNull(result, "When a SecurityException is thrown, getEnv should return null");
        } finally {
            // Restore the original security manager so other tests are unaffected.
            System.setSecurityManager(originalSecurityManager);
        }
    }

    /**
     * Verify that passing {@code null} as the key propagates the {@link NullPointerException}
     * thrown by {@code System.getenv}. The method does not catch this exception.
     */
    @Test
    void getEnv_nullKey_throwsNullPointerException() {
        Executable call = () -> OptionHelper.getEnv(null);
        assertThrows(NullPointerException.class, call, "OptionHelper.getEnv should let NullPointerException propagate when key is null");
    }
}
