package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_isMac_Test {

    private String originalOsName;
    private SecurityManager originalSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original value of the system property so we can restore it later.
        originalOsName = System.getProperty("os.name");
        // Preserve the original security manager (may be null).
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original os.name property.
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
        // Restore the original security manager.
        System.setSecurityManager(originalSecurityManager);
    }

    /* --------------------------------------------------------------
     *  Group 1 – basic cases
     * -------------------------------------------------------------- */
    private static Stream<Arguments> basicMacCases() {
        return Stream.of(
                Arguments.of("Mac OS X", true, null),
                Arguments.of("Windows 10", false, null),
                Arguments.of("macOS", false, null),
                Arguments.of("", false, null),
                Arguments.of(null, false, null)
        );
    }

    /* --------------------------------------------------------------
     *  Group 2 – additional strings containing "Mac"
     * -------------------------------------------------------------- */
    private static Stream<Arguments> additionalMacCases() {
        return Stream.of(
                Arguments.of("XMacY", true),
                Arguments.of("Linux Mac", true),
                Arguments.of("MacOSX", true),
                Arguments.of("Macintosh", true),
                Arguments.of("someMacOS", true),
                Arguments.of("MAC OS", false),
                Arguments.of("  Mac  ", true),
                Arguments.of("Mackintosh", true),
                Arguments.of("MacMac", true),
                Arguments.of("macOS", false)
        );
    }

    @Test
    void shouldReturnTrueWhenOsNameContainsMac() {
        System.setProperty("os.name", "Mac OS X");
        boolean result = EnvUtilForTests.isMac();
        assertTrue(result, "Expected isMac() to return true for OS name containing 'Mac'");
    }

    @Test
    void shouldReturnFalseWhenOsNameDoesNotContainMac() {
        System.setProperty("os.name", "Windows 10");
        boolean result = EnvUtilForTests.isMac();
        assertFalse(result, "Expected isMac() to return false for OS name not containing 'Mac'");
    }

    @Test
    void shouldReturnFalseWhenOsNamePropertyIsMissing() {
        System.clearProperty("os.name");
        boolean result = EnvUtilForTests.isMac();
        assertFalse(result, "Expected isMac() to return false when os.name property is absent");
    }

    @ParameterizedTest(name = "[{index}] os.name=''{0}'' → expected {1}")
    @MethodSource("basicMacCases")
    void shouldDetectMacInBasicScenarios(String osName,
                                         Boolean expectedResult,
                                         Class<? extends Throwable> expectedException) {
        if (osName != null) {
            System.setProperty("os.name", osName);
        } else {
            System.clearProperty("os.name");
        }

        if (expectedException != null) {
            assertThrows(expectedException, EnvUtilForTests::isMac,
                    () -> "Expected " + expectedException.getSimpleName() + " when os.name is " + osName);
        } else {
            boolean actual = EnvUtilForTests.isMac();
            assertEquals(expectedResult, actual,
                    "Unexpected result for os.name='" + osName + "'");
        }
    }

    @ParameterizedTest(name = "[{index}] os.name=''{0}'' → expected {1}")
    @MethodSource("additionalMacCases")
    void shouldDetectMacInAdditionalScenarios(String osName, boolean expected) {
        System.setProperty("os.name", osName);
        boolean actual = EnvUtilForTests.isMac();
        assertEquals(expected, actual,
                "Failed for os.name='" + osName + "'");
    }

    @Test
    void shouldPropagateSecurityExceptionWhenPropertyAccessIsForbidden() {
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                if ("os.name".equals(key)) {
                    throw new SecurityException("Access to os.name is blocked");
                }
            }
        });

        assertThrows(SecurityException.class, EnvUtilForTests::isMac,
                "Expected SecurityException when a SecurityManager blocks os.name access");
    }
}