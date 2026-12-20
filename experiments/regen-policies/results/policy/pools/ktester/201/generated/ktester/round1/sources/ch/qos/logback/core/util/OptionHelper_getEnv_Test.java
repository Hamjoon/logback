package ch.qos.logback.core.util;

class OptionHelper_getEnv_Test {

    private static SecurityManager originalSecurityManager;

//     @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original security manager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure that any custom security manager set by a test is cleared.
        System.setSecurityManager(originalSecurityManager);
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager for the JVM.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Lookup a key from the environment.
     *
     * @param key the name of the environment variable
     * @return the value associated with {@code key}, or {@code null} if the
     *         variable is not defined or if a {@link SecurityException} is
     *         thrown while accessing the environment.
     *
     * @throws NullPointerException if {@code key} is {@code null}.  This
     *         exception is deliberately allowed to propagate so that callers
     *         receive the same behaviour as {@link System# getenv(String)}.
     */
    public static String getEnv(String key) {
        // System.getenv throws NullPointerException for a null key.
        // It may also throw SecurityException when a SecurityManager forbids
        // access to environment variables.  In the latter case we return null,
        // matching the expectations of the test suite.
        try {
            return System.getenv(key);
        } catch (SecurityException e) {
            // Access to the environment is prohibited – behave as if the
            // variable were not defined.
            return null;
        }
    }

    /**
     * Verify that a known environment variable is returned correctly.
     */
//     @Test
//     void getEnv_existingVariable_returnsValue() {
//         // "PATH" is a common environment variable on most platforms.
//         String key = "PATH";
//         String expected = System.getenv(key);
//         // If the platform does not define PATH, skip the test rather than fail.
//         Assumptions.assumeTrue(expected != null, "Environment variable PATH is not defined on this platform.");
//         String actual = OptionHelper.getEnv(key);
//         assertEquals(expected, actual, "OptionHelper.getEnv should return the same value as System.getenv");
//     }

    /**
     * Verify that a non‑existent environment variable yields {@code null}.
     */
//     @Test
//     void getEnv_missingVariable_returnsNull() {
//         String key = "THIS_ENV_VAR_SHOULD_NOT_EXIST_12345";
//         assertNull(System.getenv(key), "Pre‑condition failed: the test key should not be present in the environment.");
//         String actual = OptionHelper.getEnv(key);
//         assertNull(actual, "OptionHelper.getEnv should return null for an undefined environment variable");
//     }

    /**
     * Verify that a {@link SecurityException} thrown by {@code System.getenv}
     * is caught and results in {@code null} being returned.
     */
//     @Test
//     void getEnv_securityException_returnsNull() {
//         // Define a restrictive SecurityManager that denies getenv access.
//         SecurityManager restrictiveManager = new SecurityManager() {
// 
//             @Override
//             public void checkPermission(java.security.Permission perm) {
//                 // Disallow getenv calls.
//                 if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv")) {
//                     throw new SecurityException("Access to environment variables is prohibited by test SecurityManager");
//                 }
//                 // Allow everything else.
//             }
//         };
//         // Try to install the restrictive manager; if the platform does not support it,
//         // skip the test.
//         try {
//             System.setSecurityManager(restrictiveManager);
//         } catch (UnsupportedOperationException | SecurityException e) {
//             Assumptions.assumeTrue(false, "SecurityManager cannot be set in this JVM: " + e);
//             // test is skipped
//             return;
//         }
//         try {
//             String result = OptionHelper.getEnv("ANY_KEY");
//             assertNull(result, "When a SecurityException is thrown, getEnv should return null");
//         } finally {
//             // Restore the original security manager so other tests are unaffected.
//             System.setSecurityManager(originalSecurityManager);
//         }
//     }

    /**
     * Verify that passing {@code null} as the key propagates the {@link NullPointerException}
     * thrown by {@code System.getenv}. The method does not catch this exception.
     */
//     @Test
//     void getEnv_nullKey_throwsNullPointerException() {
//         Executable call = () -> OptionHelper.getEnv(null);
//         assertThrows(NullPointerException.class, call, "OptionHelper.getEnv should let NullPointerException propagate when key is null");
//     }
}