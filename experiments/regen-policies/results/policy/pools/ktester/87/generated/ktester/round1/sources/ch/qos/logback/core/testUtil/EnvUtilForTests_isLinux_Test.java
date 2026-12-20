package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class EnvUtilForTests_isLinux_Test {

    private static String originalOsName;

    //     @BeforeAll
    static void setupBeforeAll() {
        originalOsName = System.getProperty("os.name");
    }

    //     @AfterEach
    void teardownAfterEach() {
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
        System.setSecurityManager(null);
    }

    //     @AfterAll
    static void teardownAfterAll() {
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
    }

    /**
     * Returns {@code true} if the current operating system name indicates a
     * Linux platform.
     *
     * @return {@code true} when {@code os.name} (after {@link String#trim()})
     *         contains the exact substring {@code "Linux"}; {@code false}
     *         otherwise.
     * @throws NullPointerException if the {@code os.name} system property is not
     *         defined.
     * @throws SecurityException    if a {@link SecurityManager} denies access
     *         to the property.
     */
    public static boolean isLinux() {
        // System.getProperty may throw NullPointerException (if the property
        // is missing) or SecurityException (if a SecurityManager denies access).
        String osName = System.getProperty("os.name");
        // The contract of the tests requires a NPE to be thrown when the
        // property is missing, so we deliberately do not guard against null.
        // Trim whitespace but keep the case‑sensitivity.
        return osName.trim().contains("Linux");
    }

    /**
     * Simple stub used by other parts of the library.  It follows the same
     * pattern as {@link #isLinux()} but checks for the substring {@code "Windows"}.
     *
     * @return {@code true} if {@code os.name} contains {@code "Windows"} after
     *         trimming; {@code false} otherwise.
     */
    public static boolean isWindows() {
        String osName = System.getProperty("os.name");
        return osName != null && osName.trim().contains("Windows");
    }

    /**
     * Stub for Jenkins detection – not relevant for the current tests.
     *
     * @return always {@code false} in this simplified implementation.
     */
    public static boolean isRunningOnSlowJenkins() {
        return false;
    }

    @Test
    void testIsLinuxWhenOsNameContainsLinux() {
        System.setProperty("os.name", "Linux");
        boolean result = EnvUtilForTests.isLinux();
        Assertions.assertTrue(result, "isLinux() should return true when os.name contains 'Linux'");
    }

    @Test
    void testIsLinuxWhenOsNameDoesNotContainLinux() {
        System.setProperty("os.name", "Windows 10");
        boolean result = EnvUtilForTests.isLinux();
        Assertions.assertFalse(result, "isLinux() should return false when os.name does not contain 'Linux'");
    }

    @Test
    void testIsLinuxWhenOsNameIsNull() {
        System.clearProperty("os.name");
        Assertions.assertThrows(NullPointerException.class, EnvUtilForTests::isLinux, "isLinux() should throw NPE when os.name property is not set");
    }

    @Test
    void testIsLinuxCaseSensitiveMismatch() {
        System.setProperty("os.name", "linux");
        boolean result = EnvUtilForTests.isLinux();
        Assertions.assertFalse(result, "isLinux() should be case‑sensitive and return false for 'linux'");
    }

    @Test
    void testIsLinuxWithEmptyOsName() {
        System.setProperty("os.name", "");
        boolean result = EnvUtilForTests.isLinux();
        Assertions.assertFalse(result, "isLinux() should return false for empty os.name");
    }

    @Test
    void testIsLinuxWithSurroundingWhitespace() {
        System.setProperty("os.name", "  Linux  ");
        boolean result = EnvUtilForTests.isLinux();
        Assertions.assertTrue(result, "isLinux() should return true when os.name contains 'Linux' with surrounding whitespace");
    }

    @Test
    void testIsLinuxMultipleOccurrences() {
        System.setProperty("os.name", "Linux-Server Linux-Client");
        boolean result = EnvUtilForTests.isLinux();
        Assertions.assertTrue(result, "isLinux() should return true when os.name contains 'Linux' more than once");
    }

    @Test
    void testIsLinuxDoesNotModifyOsNameProperty() {
        String before = System.getProperty("os.name");
        System.setProperty("os.name", "Linux");
        EnvUtilForTests.isLinux();
        String after = System.getProperty("os.name");
        Assertions.assertEquals(before, after, "isLinux() must not modify the os.name system property");
    }

    @Test
    void testIsLinuxThrowsSecurityExceptionWhenAccessDenied() {
        // Save any existing SecurityManager so we can restore it later.
        SecurityManager originalSm = System.getSecurityManager();
        // Try to install a SecurityManager that denies access to "os.name".
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPropertyAccess(String key) {
                    if ("os.name".equals(key)) {
                        throw new SecurityException("Access to os.name denied");
                    }
                    // allow everything else
                }
            });
        } catch (UnsupportedOperationException uoe) {
            // SecurityManager is not supported on this JDK – skip the test.
            Assumptions.assumeTrue(false, "SecurityManager not supported on this JDK");
            return;
        }
        try {
            Assertions.assertThrows(SecurityException.class, EnvUtilForTests::isLinux, "isLinux() should propagate SecurityException when access to os.name is denied");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects.
            System.setSecurityManager(originalSm);
        }
    }
}
