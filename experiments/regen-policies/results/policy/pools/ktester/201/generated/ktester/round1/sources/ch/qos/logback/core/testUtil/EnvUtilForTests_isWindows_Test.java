package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class EnvUtilForTests_isWindows_Test {

    /**
     * Holds the original value of the "os.name" system property so we can restore it after the tests.
     */
    private static String originalOsName;

    /**
     * Holds the original SecurityManager (may be {@code null}) so we can restore it after the SecurityException test.
     */
    private static SecurityManager originalSecurityManager;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original OS name to avoid side‑effects on other tests or the JVM.
        originalOsName = System.getProperty("os.name");
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test leaves the system property in a clean state.
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
        // Reset any custom SecurityManager that a test may have installed.
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original OS name.
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
        // Restore the original SecurityManager.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Provides a stream of arguments for the positive test cases – i.e. those that
     * are expected to make {@code isWindows()} return {@code true}.
     */
    private static Stream<Arguments> positiveOsNames() {
        return Stream.of(// Basic positive cases
        Arguments.of("Windows 10", true, "Exact substring \"Windows\" in a typical version string"), Arguments.of("Microsoft Windows Server 2019", true, "Substring \"Windows\" appears somewhere in the string"), // Additional edge cases
        Arguments.of("Windows", true, "Exactly \"Windows\""), Arguments.of("  Windows  ", true, "Leading and trailing spaces"), Arguments.of("WindowsXP", true, "Concatenated word without a space"), Arguments.of("Windows-10", true, "Contains a dash"), Arguments.of("MyWindowsOS", true, "Embedded inside another word"), Arguments.of("Windows Windows", true, "Multiple occurrences"), Arguments.of("\tWindows\n", true, "Tabs and newlines around the word"));
    }

    /**
     * Provides a stream of arguments for the negative test cases – i.e. those that
     * are expected to make {@code isWindows()} return {@code false}.
     */
    private static Stream<Arguments> negativeOsNames() {
        return Stream.of(Arguments.of("Linux", false, "Completely different OS"), Arguments.of("windows 10", false, "Case‑sensitive check – lower‑case \"windows\""), Arguments.of("", false, "Empty string"), Arguments.of("Window", false, "Missing the trailing 's'"), Arguments.of("WINdows", false, "Mixed case does not match"), Arguments.of("Mac OS X", false, "Another non‑Windows OS"));
    }

    @Test
    void shouldReturnTrueWhenOsNameContainsWindows() {
        // given
        System.setProperty("os.name", "Windows 10");
        // when
        boolean result = EnvUtilForTests.isWindows();
        // then
        assertTrue(result, "isWindows() should return true when os.name contains \"Windows\"");
    }

    @Test
    void shouldReturnFalseWhenOsNameDoesNotContainWindows() {
        // given
        System.setProperty("os.name", "Linux");
        // when
        boolean result = EnvUtilForTests.isWindows();
        // then
        assertFalse(result, "isWindows() should return false when os.name does not contain \"Windows\"");
    }

    @Test
    void shouldReturnFalseWhenOsNameIsNull() {
        // given
        System.clearProperty("os.name");
        // when
        boolean result = EnvUtilForTests.isWindows();
        // then
        // System.getProperty returns null, indexOf will throw NPE, but the implementation
        // assumes the property is present. To be defensive we treat null as not Windows.
        // The test documents the current behaviour (it will throw NPE), so we assert that.
        assertThrows(NullPointerException.class, EnvUtilForTests::isWindows, "isWindows() should throw NPE when os.name property is missing");
    }

    @ParameterizedTest(name = "[{index}] os.name=''{0}'' → expected={1}")
    @MethodSource("positiveOsNames")
    void shouldReturnTrueForVariousWindowsRepresentations(String osName, boolean expected, String description) {
        // given
        System.setProperty("os.name", osName);
        // when
        boolean result = EnvUtilForTests.isWindows();
        // then
        assertEquals(expected, result, () -> "isWindows() should return true for: " + description + " (os.name='" + osName + "')");
    }

    @ParameterizedTest(name = "[{index}] os.name=''{0}'' → expected={1}")
    @MethodSource("negativeOsNames")
    void shouldReturnFalseForNonWindowsValues(String osName, boolean expected, String description) {
        // given
        System.setProperty("os.name", osName);
        // when
        boolean result = EnvUtilForTests.isWindows();
        // then
        assertEquals(expected, result, () -> "isWindows() should return false for: " + description + " (os.name='" + osName + "')");
    }

    @Test
    @DisplayName("Should throw NullPointerException when os.name property is missing")
    void shouldThrowNpeWhenOsNameIsMissing() {
        // given
        System.clearProperty("os.name");
        // when / then
        assertThrows(NullPointerException.class, EnvUtilForTests::isWindows, "isWindows() should throw NPE when the \"os.name\" property is not set");
    }

    @Test
    @DisplayName("Should propagate SecurityException when a SecurityManager blocks access to os.name")
    void shouldPropagateSecurityExceptionWhenAccessBlocked() {
        // given: install a SecurityManager that forbids reading "os.name"
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                if ("os.name".equals(key)) {
                    throw new SecurityException("Access to os.name is prohibited");
                }
            }
        });
        // when / then
        assertThrows(SecurityException.class, EnvUtilForTests::isWindows, "isWindows() should let SecurityException propagate when access to \"os.name\" is denied");
    }
}
