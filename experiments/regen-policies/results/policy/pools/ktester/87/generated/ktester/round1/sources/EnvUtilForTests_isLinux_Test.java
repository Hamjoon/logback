package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class EnvUtilForTests_isLinux_Test {

    private static String originalOsName;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original OS name so we can restore it later
        originalOsName = System.getProperty("os.name");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the property after each test to avoid cross‑test contamination
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
        // Also clear any custom SecurityManager that a test may have installed
        System.setSecurityManager(null);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the original value is restored after all tests have run
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
    }

    @Test
    void testIsLinuxWhenOsNameContainsLinux() {
        System.setProperty("os.name", "Linux");
        boolean result = EnvUtilForTests.isLinux();
        assertTrue(result, "isLinux() should return true when os.name contains 'Linux'");
    }

    @Test
    void testIsLinuxWhenOsNameDoesNotContainLinux() {
        System.setProperty("os.name", "Windows 10");
        boolean result = EnvUtilForTests.isLinux();
        assertFalse(result, "isLinux() should return false when os.name does not contain 'Linux'");
    }

    @Test
    void testIsLinuxWhenOsNameIsNull() {
        System.clearProperty("os.name");
        // The implementation uses System.getProperty(...).indexOf(...), which
        // throws a NullPointerException when the property is missing.
        assertThrows(NullPointerException.class, EnvUtilForTests::isLinux, "isLinux() should throw NPE when os.name property is not set");
    }

    @Test
    void testIsLinuxCaseSensitiveMismatch() {
        System.setProperty("os.name", "linux");
        boolean result = EnvUtilForTests.isLinux();
        assertFalse(result, "isLinux() should be case‑sensitive and return false for 'linux'");
    }

    @Test
    void testIsLinuxWithEmptyOsName() {
        System.setProperty("os.name", "");
        boolean result = EnvUtilForTests.isLinux();
        assertFalse(result, "isLinux() should return false for empty os.name");
    }

    @Test
    void testIsLinuxWithSurroundingWhitespace() {
        System.setProperty("os.name", "  Linux  ");
        boolean result = EnvUtilForTests.isLinux();
        assertTrue(result, "isLinux() should return true when os.name contains 'Linux' with surrounding whitespace");
    }

    @Test
    void testIsLinuxMultipleOccurrences() {
        System.setProperty("os.name", "Linux-Server Linux-Client");
        boolean result = EnvUtilForTests.isLinux();
        assertTrue(result, "isLinux() should return true when os.name contains 'Linux' more than once");
    }

    @Test
    void testIsLinuxDoesNotModifyOsNameProperty() {
        String before = System.getProperty("os.name");
        System.setProperty("os.name", "Linux");
        EnvUtilForTests.isLinux();
        String after = System.getProperty("os.name");
        assertEquals(before, after, "isLinux() must not modify the os.name system property");
    }

    @Test
    void testIsLinuxThrowsSecurityExceptionWhenAccessDenied() {
        // Save any existing SecurityManager so we can restore it later
        SecurityManager originalSm = System.getSecurityManager();
        // Attempt to install a custom SecurityManager that denies access to
        // the "os.name" property.  If the platform does not support installing
        // a SecurityManager we skip the test.
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPropertyAccess(String key) {
                    if ("os.name".equals(key)) {
                        throw new SecurityException("Access to os.name denied");
                    }
                    // Allow all other checks
                }
            });
        } catch (UnsupportedOperationException uoe) {
            // SecurityManager support is not available on this JDK – skip the test.
            // Using JUnit's assumption mechanism marks the test as skipped.
            Assumptions.assumeTrue(false, "SecurityManager not supported on this JDK");
            return;
        }
        try {
            // The call should propagate the SecurityException thrown by the
            // custom SecurityManager.
            assertThrows(SecurityException.class, EnvUtilForTests::isLinux, "isLinux() should propagate SecurityException when access to os.name is denied");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(originalSm);
        }
    }
}
