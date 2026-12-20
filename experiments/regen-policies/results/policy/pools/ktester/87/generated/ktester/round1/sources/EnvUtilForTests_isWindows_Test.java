package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.stream.Stream;

class EnvUtilForTests_isWindows_Test {

    private static String originalOsName;

    /**
     * A {@link SecurityManager} that throws {@link SecurityException} whenever
     * code attempts to read the system property {@code os.name}.
     */
    private static class DenyOsNameSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            // Allow everything else
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            // Allow everything else
        }

        @Override
        public void checkPropertyAccess(String key) {
            if ("os.name".equals(key)) {
                throw new SecurityException("Access to system property 'os.name' is denied by test SecurityManager");
            }
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original value once for the whole test suite
        originalOsName = System.getProperty("os.name");
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the OS name after each test to avoid side‑effects
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
        // Reset any custom SecurityManager that a test may have installed
        if (System.getSecurityManager() instanceof DenyOsNameSecurityManager) {
            System.setSecurityManager(null);
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the original value is put back for any other test classes that may run later
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
    }

    /**
     * Supplies a stream of arguments covering all positive and negative cases
     * described in the JSON test specification.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideOsNames() {
        return Stream.of(// Exact match
        org.junit.jupiter.params.provider.Arguments.of("Windows 10", true), // Substring within a longer string
        org.junit.jupiter.params.provider.Arguments.of("WindowsServer2019", true), // No occurrence
        org.junit.jupiter.params.provider.Arguments.of("Linux", false), // Empty string
        org.junit.jupiter.params.provider.Arguments.of("", false), // Lower‑case (case‑sensitive check)
        org.junit.jupiter.params.provider.Arguments.of("windows 10", false), // Leading / trailing whitespace
        org.junit.jupiter.params.provider.Arguments.of("  Windows 10  ", true), // Upper‑case (fails case‑sensitive check)
        org.junit.jupiter.params.provider.Arguments.of("WINDOWS 10", false), // Mixed‑case variation
        org.junit.jupiter.params.provider.Arguments.of("WinDows 10", false), // Multiple occurrences
        org.junit.jupiter.params.provider.Arguments.of("WindowsWindows", true), // Space before the word
        org.junit.jupiter.params.provider.Arguments.of("My Windows Machine", true));
    }

    @Test
    void shouldReturnTrueWhenOsNameContainsWindows() {
        // given
        System.setProperty("os.name", "Windows 10");
        // when
        boolean result = EnvUtilForTests.isWindows();
        // then
        assertTrue(result, "isWindows() should return true when os.name contains 'Windows'");
    }

    @Test
    void shouldReturnFalseWhenOsNameDoesNotContainWindows() {
        // given
        System.setProperty("os.name", "Linux");
        // when
        boolean result = EnvUtilForTests.isWindows();
        // then
        assertFalse(result, "isWindows() should return false when os.name does not contain 'Windows'");
    }

    @Test
    void shouldReturnFalseWhenOsNameIsNull() {
        // given
        System.clearProperty("os.name");
        // when / then
        // The implementation will throw a NullPointerException if os.name is null.
        // We verify that behaviour rather than catching it, because the method does not guard against null.
        assertThrows(NullPointerException.class, EnvUtilForTests::isWindows, "isWindows() should throw NPE when os.name property is not set");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the normal behaviour of isWindows()
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] os.name=''{0}'' → expected={1}")
    @MethodSource("provideOsNames")
    void shouldDetectWindowsCorrectly(String osName, boolean expected) {
        // given
        System.setProperty("os.name", osName);
        // when
        boolean result = EnvUtilForTests.isWindows();
        // then
        assertEquals(expected, result, () -> "isWindows() returned " + result + " for os.name='" + osName + "'");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenOsNameIsNull() {
        // given
        System.clearProperty("os.name");
        // when / then
        assertThrows(NullPointerException.class, EnvUtilForTests::isWindows, "isWindows() should throw NPE when os.name property is not set");
    }

    @Test
    void shouldPropagateSecurityExceptionWhenPropertyAccessIsDenied() {
        // given: install a SecurityManager that denies read access to "os.name"
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new DenyOsNameSecurityManager());
        // when / then
        try {
            assertThrows(SecurityException.class, EnvUtilForTests::isWindows, "isWindows() should propagate SecurityException when access to os.name is denied");
        } finally {
            // restore the original SecurityManager (handled also in @AfterEach)
            System.setSecurityManager(original);
        }
    }
}
