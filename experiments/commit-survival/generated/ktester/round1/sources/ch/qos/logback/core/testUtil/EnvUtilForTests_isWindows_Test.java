package ch.qos.logback.core.testUtil;

class EnvUtilForTests_isWindows_Test {

    private static String originalOsName;

    private static SecurityManager originalSecurityManager;

    /**
     * Helper SecurityManager that throws a configurable exception when
     * {@code System.getProperty("os.name")} is accessed.
     */
    private static final class BlockingSecurityManager extends SecurityManager {

        private final Class<? extends RuntimeException> exceptionToThrow;

        BlockingSecurityManager(Class<? extends RuntimeException> exceptionToThrow) {
            this.exceptionToThrow = exceptionToThrow;
        }

        @Override
        public void checkPermission(java.security.Permission perm) {
            // Allow everything else.
        }

        @Override
        public void checkPropertyAccess(String key) {
            if ("os.name".equals(key)) {
                try {
                    // Instantiate the exception (must have a no‑arg constructor).
                    throw exceptionToThrow.getDeclaredConstructor().newInstance();
                } catch (ReflectiveOperationException e) {
                    // Fallback – shouldn't happen for the used exception types.
                    throw new SecurityException("Unable to instantiate exception", e);
                }
            }
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original OS name and security manager so we can restore them later.
        originalOsName = System.getProperty("os.name");
        originalSecurityManager = System.getSecurityManager();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original OS name.
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
        // Restore the original SecurityManager (if any).
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Returns {@code true} if the current JDK allows installing a {@link SecurityManager}.
     */
    private static boolean canInstallSecurityManager() {
        try {
            // Try to install a dummy manager and then restore the original one.
            System.setSecurityManager(new SecurityManager());
            System.setSecurityManager(originalSecurityManager);
            return true;
        } catch (UnsupportedOperationException | SecurityException e) {
            // Some JDKs (e.g., recent releases) prohibit installing a SecurityManager.
            return false;
        }
    }

    /**
     * Returns {@code true} if the current operating system name (as reported by
     * {@code System.getProperty("os.name")} ) contains the exact string
     * {@code "Windows"}.
     *
     * <p>The check is case‑sensitive; e.g. {@code "windows 10"} returns {@code false}.
     * The method deliberately does not catch {@link SecurityException} or
     * {@link java.security.AccessControlException} so that callers see the same
     * exception that a {@link SecurityManager} may throw when the property access
     * is blocked.</p>
     *
     * @return {@code true} if the OS name contains {@code "Windows"}, otherwise {@code false}
     * @throws NullPointerException if the {@code os.name} system property is not set
     */
    public static boolean isWindows() {
        // Let any SecurityException / AccessControlException propagate.
        String osName = System.getProperty("os.name");
        // The test suite expects a NPE when the property is missing.
        return osName.contains("Windows");
    }

    /**
     * Stub implementation – the original library uses this method to decide
     * whether the current Jenkins instance is known to be slow.  It is not used
     * by the supplied tests, but keeping the method avoids compilation problems
     * for other classes that might depend on it.
     *
     * @return {@code false} – a safe default for the test environment.
     */
    public static boolean isRunningOnSlowJenkins() {
        // A realistic implementation would inspect environment variables or
        // system properties.  For the purposes of the unit‑tests a constant
        // value is sufficient.
        return false;
    }

//     @Test
//     void whenOsNameContainsWindows_thenIsWindowsReturnsTrue() {
//         // given
//         System.setProperty("os.name", "Windows 10");
//         // when
//         boolean result = EnvUtilForTests.isWindows();
//         // then
//         assertTrue(result, "Expected isWindows() to return true for OS name containing 'Windows'");
//     }

//     @Test
//     void whenOsNameDoesNotContainWindows_thenIsWindowsReturnsFalse() {
//         // given
//         System.setProperty("os.name", "Linux");
//         // when
//         boolean result = EnvUtilForTests.isWindows();
//         // then
//         assertFalse(result, "Expected isWindows() to return false for OS name not containing 'Windows'");
//     }

//     @Test
//     void whenOsNameContainsWindowsInDifferentCase_thenIsWindowsReturnsFalse() {
//         // given
//         // lower‑case 'w'
//         System.setProperty("os.name", "windows 10");
//         // when
//         boolean result = EnvUtilForTests.isWindows();
//         // then
//         assertFalse(result, "Expected isWindows() to be case‑sensitive and return false for lower‑case 'windows'");
//     }

//     @Test
//     void whenOsNamePropertyIsMissing_thenIsWindowsThrowsNullPointerException() {
//         // given
//         System.clearProperty("os.name");
//         // when / then
//         assertThrows(NullPointerException.class, EnvUtilForTests::isWindows, "Expected isWindows() to throw NPE when 'os.name' system property is not set");
//     }

//     @ParameterizedTest(name = "[{index}] os.name=''{0}'' → true")
//     @ValueSource(strings = { // Windows word anywhere
//     // leading space
//     // trailing space
//     // no separating space
//     "Microsoft Windows Server 2019", // as part of longer token
//     " Windows 10", // Windows followed by a non‑breaking space
//     "Windows 10 ", "Windows10", "MyWindowsOS", "Windows\u00A0Server" })
//     void whenOsNameContainsWindowsInVariousForms_thenIsWindowsReturnsTrue(String osName) {
//         // given
//         System.setProperty("os.name", osName);
//         // when
//         boolean result = EnvUtilForTests.isWindows();
//         // then
//         assertTrue(result, () -> "Expected isWindows() to return true for os.name='" + osName + "'");
//     }

//     @ParameterizedTest(name = "[{index}] os.name=''{0}'' → false")
//     @ValueSource(strings = { // no Windows word
//     // lower‑case
//     // upper‑case (case‑sensitive)
//     // empty string
//     "Linux", "windows 10", "WINDOWS 10", "" })
//     void whenOsNameDoesNotMatchExactly_thenIsWindowsReturnsFalse(String osName) {
//         // given
//         System.setProperty("os.name", osName);
//         // when
//         boolean result = EnvUtilForTests.isWindows();
//         // then
//         assertFalse(result, () -> "Expected isWindows() to return false for os.name='" + osName + "'");
//     }

//     @Test
//     void whenSecurityManagerDeniesOsNameAccess_withSecurityException() {
//         // Skip the test on JDKs where installing a SecurityManager is prohibited.
//         Assumptions.assumeTrue(canInstallSecurityManager(), "SecurityManager cannot be installed on this JDK – test skipped.");
//         // given: a SecurityManager that throws SecurityException on property access
//         System.setSecurityManager(new BlockingSecurityManager(SecurityException.class));
//         // when / then: the same exception must propagate out of isWindows()
//         assertThrows(SecurityException.class, EnvUtilForTests::isWindows, "Expected isWindows() to propagate SecurityException from SecurityManager");
//     }

//     @Test
//     void whenSecurityManagerDeniesOsNameAccess_withAccessControlException() {
//         // Skip the test on JDKs where installing a SecurityManager is prohibited.
//         Assumptions.assumeTrue(canInstallSecurityManager(), "SecurityManager cannot be installed on this JDK – test skipped.");
//         // given: a SecurityManager that throws AccessControlException on property access
//         System.setSecurityManager(new BlockingSecurityManager(AccessControlException.class));
//         // when / then: the same exception must propagate out of isWindows()
//         assertThrows(AccessControlException.class, EnvUtilForTests::isWindows, "Expected isWindows() to propagate AccessControlException from SecurityManager");
//     }
}