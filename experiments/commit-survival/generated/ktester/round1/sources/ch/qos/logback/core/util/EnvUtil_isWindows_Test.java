package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isWindows_Test {

    /**
     * Holds the original value of {@code os.name} so it can be restored after each test.
     */
    private String originalOsName;

    /**
     * Holds the original {@link SecurityManager} so it can be restored after each test.
     */
    private SecurityManager originalSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the current OS name before we manipulate it in a test.
        originalOsName = System.getProperty("os.name");
        // Preserve the current SecurityManager (may be null).
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original OS name (or clear it if it was originally unset).
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
        // Restore the original SecurityManager.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Supplies a stream of arguments: the value to set for {@code os.name},
     * the expected boolean result, and a short description used only for
     * readability of the test report.
     */
    private static Stream<Arguments> osNameProvider() {
        return Stream.of(// Basic true cases
        Arguments.of("Windows 10", true, "Starts with \"Windows\" and a space"), Arguments.of("Windows", true, "Exactly \"Windows\""), Arguments.of("WindowsServer", true, "Starts with \"Windows\" without a space"), Arguments.of("WindowsXP", true, "Starts with \"Windows\" followed by letters"), Arguments.of("Windows-10", true, "Starts with \"Windows\" followed by hyphen"), Arguments.of("Windows\n10", true, "Starts with \"Windows\" followed by newline"), Arguments.of("Windows" + "A".repeat(500), true, "Very long string starting with \"Windows\""), // Basic false cases
        Arguments.of("Linux", false, "Does not start with \"Windows\""), Arguments.of("Mac OS X", false, "Does not start with \"Windows\""), Arguments.of("windows 10", false, "Lower‑case \"w\" – case sensitive"), Arguments.of("", false, "Empty string"), Arguments.of(" Windows 10", false, "Leading whitespace prevents prefix match"));
    }

    @Test
    @DisplayName("isWindows() returns true when os.name starts with 'Windows'")
    void shouldReturnTrueForWindowsOs() {
        // given
        System.setProperty("os.name", "Windows 10");
        // when
        boolean result = EnvUtil.isWindows();
        // then
        assertTrue(result, "Expected isWindows() to be true for 'Windows 10'");
    }

    @Test
    @DisplayName("isWindows() returns false when os.name does not start with 'Windows'")
    void shouldReturnFalseForNonWindowsOs() {
        // given
        System.setProperty("os.name", "Linux");
        // when
        boolean result = EnvUtil.isWindows();
        // then
        assertFalse(result, "Expected isWindows() to be false for 'Linux'");
    }

    @Test
    @DisplayName("isWindows() returns false for an OS name that merely contains the word Windows")
    void shouldReturnFalseWhenWindowsIsNotAtStart() {
        // given
        System.setProperty("os.name", "MyWindowsOS");
        // when
        boolean result = EnvUtil.isWindows();
        // then
        assertFalse(result, "Expected isWindows() to be false when 'Windows' is not the prefix");
    }

    @Test
    @DisplayName("isWindows() throws NullPointerException when os.name property is missing")
    void shouldThrowWhenOsNameMissing() {
        // given
        System.clearProperty("os.name");
        // when / then
        Assertions.assertThrows(NullPointerException.class, EnvUtil::isWindows, "Expected isWindows() to throw NPE when os.name is not set");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("osNameProvider")
    @DisplayName("isWindows() returns expected boolean for various os.name values")
    void shouldReturnExpectedResultForVariousOsNames(String osName, boolean expected, String description) {
        // given
        System.setProperty("os.name", osName);
        // when
        boolean result = EnvUtil.isWindows();
        // then
        assertEquals(expected, result, () -> "Unexpected result for os.name = \"" + osName + "\": " + description);
    }

    @Test
    @DisplayName("isWindows() propagates SecurityException when a SecurityManager blocks property access")
    void shouldPropagateSecurityExceptionWhenPropertyAccessDenied() {
        // given: a SecurityManager that denies read access to "os.name"
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                if ("os.name".equals(key)) {
                    throw new SecurityException("Access to property 'os.name' is denied");
                }
            }
        });
        // when / then
        assertThrows(SecurityException.class, EnvUtil::isWindows, "Expected isWindows() to propagate SecurityException from SecurityManager");
    }
}
