package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.Permission;

@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_isLinux_Test {

    private String originalOsName;

    /**
     * Preserve the original SecurityManager so we can restore it after each test.
     */
    private SecurityManager originalSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original "os.name" system property so we can restore it later.
        originalOsName = System.getProperty("os.name");
        // Preserve the original SecurityManager.
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original "os.name" system property (or clear it if it was null).
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
        // Restore the original SecurityManager (if any).
        System.setSecurityManager(originalSecurityManager);
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> additionalOsNameProvider() {
        return Stream.of(// leading/trailing spaces – indexOf still finds the substring
        org.junit.jupiter.params.provider.Arguments.of("  Linux  ", true), // empty string – no match
        org.junit.jupiter.params.provider.Arguments.of("", false), // all uppercase – case‑sensitive, no match
        org.junit.jupiter.params.provider.Arguments.of("LINUX", false), // newline before the word – still a match
        org.junit.jupiter.params.provider.Arguments.of("\nLinux", true));
    }

    @Test
    void shouldReturnTrueWhenOsNameContainsLinux() {
        // given
        System.setProperty("os.name", "Linux");
        // when
        boolean result = EnvUtilForTests.isLinux();
        // then
        assertTrue(result, "isLinux() should return true when os.name contains \"Linux\"");
    }

    @Test
    void shouldReturnTrueWhenOsNameContainsLinuxAsPartOfLongerString() {
        // given
        System.setProperty("os.name", "MyLinuxDistribution 5.10");
        // when
        boolean result = EnvUtilForTests.isLinux();
        // then
        assertTrue(result, "isLinux() should return true when os.name contains \"Linux\" anywhere in the string");
    }

    @Test
    void shouldReturnFalseWhenOsNameDoesNotContainLinux() {
        // given
        System.setProperty("os.name", "Windows 10");
        // when
        boolean result = EnvUtilForTests.isLinux();
        // then
        assertFalse(result, "isLinux() should return false when os.name does not contain \"Linux\"");
    }

    @Test
    void shouldReturnFalseWhenOsNameIsNull() {
        // given
        System.clearProperty("os.name");
        // when
        boolean result = EnvUtilForTests.isLinux();
        // then
        assertFalse(result, "isLinux() should return false when os.name property is not set (null)");
    }

    @Test
    void shouldReturnTrueWhenOsNameContainsExactLinux() {
        // given
        System.setProperty("os.name", "Linux");
        // when
        boolean result = EnvUtilForTests.isLinux();
        // then
        assertTrue(result, "isLinux() should return true when os.name contains \"Linux\"");
    }

    @Test
    void shouldReturnFalseWhenOsNameContainsLinuxInDifferentCase() {
        // given
        // lower‑case
        System.setProperty("os.name", "linux");
        // when
        boolean result = EnvUtilForTests.isLinux();
        // then
        assertFalse(result, "isLinux() should be case‑sensitive; lower‑case \"linux\" must return false");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenOsNamePropertyIsMissing() {
        // given: remove the property so System.getProperty returns null
        System.clearProperty("os.name");
        // when / then
        assertThrows(NullPointerException.class, EnvUtilForTests::isLinux, "When os.name is not set, isLinux() should propagate NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] os.name=''{0}'' → expected={1}")
    @MethodSource("additionalOsNameProvider")
    void shouldHandleVariousOsNameValues(String osName, boolean expected) {
        // given
        if (osName == null) {
            System.clearProperty("os.name");
        } else {
            System.setProperty("os.name", osName);
        }
        // when
        boolean result = EnvUtilForTests.isLinux();
        // then
        assertEquals(expected, result, () -> String.format("isLinux() with os.name='%s' should return %s", osName, expected));
    }

    @Test
    void shouldPropagateSecurityExceptionWhenPropertyReadIsDenied() {
        // given: install a SecurityManager that forbids reading "os.name"
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPropertyAccess(String key) {
                if ("os.name".equals(key)) {
                    throw new SecurityException("Access to os.name denied");
                }
                // allow other properties
            }

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }
        });
        // when / then
        assertThrows(SecurityException.class, EnvUtilForTests::isLinux, "A SecurityException from System.getProperty should propagate out of isLinux()");
    }
}
