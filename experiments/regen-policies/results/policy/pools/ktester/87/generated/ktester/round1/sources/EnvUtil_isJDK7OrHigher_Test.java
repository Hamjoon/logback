package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK7OrHigher_Test {

    /**
     * Holds the original {@code java.version} system property value.
     */
    private String savedVersion;

    @BeforeEach
    void setupBeforeEach() {
        // Capture the current system property before each test runs.
        savedVersion = System.getProperty("java.version");
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original value (or clear it if it was not set).
        if (savedVersion == null) {
            System.clearProperty("java.version");
        } else {
            System.setProperty("java.version", savedVersion);
        }
    }

    /**
     * Supplies version strings together with the expected outcome.
     */
    private static Stream<Arguments> jdkVersionProvider() {
        return Stream.of(// Versions below 7 → false
        Arguments.of("1.4.xx", false, "JDK 1.4 should not be considered JDK 7 or higher"), Arguments.of("1.5", false, "JDK 1.5 should not be considered JDK 7 or higher"), Arguments.of("1.6.0_45", false, "System property java.version = \"1.6.0_45\" (JDK 6) should return false"), Arguments.of("6", false, "Legacy version string \"6\" (JDK 6) should return false"), // Exactly 7 → true
        Arguments.of("1.7.xx", true, "JDK 1.7 should be considered JDK 7 or higher"), Arguments.of("1.7.0_80", true, "System property java.version = \"1.7.0_80\" (JDK 7 update) should return true"), Arguments.of("7-ea", true, "Early‑access JDK 7 should be interpreted as JDK 7 or higher"), // 8 and newer → true
        Arguments.of("1.8.xx", true, "JDK 1.8 should be considered JDK 7 or higher"), Arguments.of("1.8.0_212", true, "System property java.version = \"1.8.0_212\" (JDK 8) should return true"), Arguments.of("9", true, "JDK 9 should be considered JDK 7 or higher"), Arguments.of("9.xx", true, "JDK 9 (with suffix) should be considered JDK 7 or higher"), Arguments.of("10", true, "JDK 10 should be considered JDK 7 or higher"), Arguments.of("10.0.1", true, "System property java.version = \"10.0.1\" (JDK 10) should return true"), Arguments.of("11.0.2", true, "System property java.version = \"11.0.2\" (JDK 11) should return true"), Arguments.of("18.3+xx", true, "JDK 18 should be considered JDK 7 or higher"), // Invalid / unknown → false
        Arguments.of("invalid-version", false, "Non‑numeric version should be treated as unknown and return false"), Arguments.of(null, false, "When the system property java.version is not set (null) the method should safely return false"));
    }

    @Test
    void whenJavaVersionIs4_thenIsJDK7OrHigherIsFalse() {
        System.setProperty("java.version", "1.4.xx");
        assertFalse(EnvUtil.isJDK7OrHigher(), "JDK 1.4 should not be considered JDK 7 or higher");
    }

    @Test
    void whenJavaVersionIs5_thenIsJDK7OrHigherIsFalse() {
        System.setProperty("java.version", "1.5");
        assertFalse(EnvUtil.isJDK7OrHigher(), "JDK 1.5 should not be considered JDK 7 or higher");
    }

    @Test
    void whenJavaVersionIs6_thenIsJDK7OrHigherIsFalse() {
        System.setProperty("java.version", "1.6.xx");
        assertFalse(EnvUtil.isJDK7OrHigher(), "JDK 1.6 should not be considered JDK 7 or higher");
    }

    @Test
    void whenJavaVersionIs7_thenIsJDK7OrHigherIsTrue() {
        System.setProperty("java.version", "1.7.xx");
        assertTrue(EnvUtil.isJDK7OrHigher(), "JDK 1.7 should be considered JDK 7 or higher");
    }

    @Test
    void whenJavaVersionIs8_thenIsJDK7OrHigherIsTrue() {
        System.setProperty("java.version", "1.8.xx");
        assertTrue(EnvUtil.isJDK7OrHigher(), "JDK 1.8 should be considered JDK 7 or higher");
    }

    @Test
    void whenJavaVersionIs9_thenIsJDK7OrHigherIsTrue() {
        System.setProperty("java.version", "9");
        assertTrue(EnvUtil.isJDK7OrHigher(), "JDK 9 should be considered JDK 7 or higher");
    }

    @Test
    void whenJavaVersionIs9WithSuffix_thenIsJDK7OrHigherIsTrue() {
        System.setProperty("java.version", "9.xx");
        assertTrue(EnvUtil.isJDK7OrHigher(), "JDK 9 (with suffix) should be considered JDK 7 or higher");
    }

    @Test
    void whenJavaVersionIs10_thenIsJDK7OrHigherIsTrue() {
        System.setProperty("java.version", "10");
        assertTrue(EnvUtil.isJDK7OrHigher(), "JDK 10 should be considered JDK 7 or higher");
    }

    @Test
    void whenJavaVersionIs18_thenIsJDK7OrHigherIsTrue() {
        System.setProperty("java.version", "18.3+xx");
        assertTrue(EnvUtil.isJDK7OrHigher(), "JDK 18 should be considered JDK 7 or higher");
    }

    @Test
    void whenJavaVersionIsNull_thenIsJDK7OrHigherIsFalse() {
        System.clearProperty("java.version");
        assertFalse(EnvUtil.isJDK7OrHigher(), "Absent java.version property should be treated as not JDK 7 or higher");
    }

    /**
     * Parameterised test that covers a wide range of version strings.
     *
     * The data originates from the JSON test specification and from the
     * manually‑written tests that were already present.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("jdkVersionProvider")
    void testIsJDK7OrHigher(String version, boolean expected, String description) {
        if (version != null) {
            System.setProperty("java.version", version);
        } else {
            System.clearProperty("java.version");
        }
        assertEquals(expected, EnvUtil.isJDK7OrHigher(), description);
    }

    /**
     * Simulates a {@link SecurityException} while reading the system property.
     * The method is expected to catch the exception and return {@code false}.
     */
    @Test
    void whenSecurityExceptionDuringPropertyRead_thenIsJDK7OrHigherIsFalse() {
        try (MockedStatic<System> systemMock = Mockito.mockStatic(System.class)) {
            systemMock.when(() -> System.getProperty("java.version")).thenThrow(new SecurityException("Access denied"));
            assertFalse(EnvUtil.isJDK7OrHigher(), "A SecurityException while reading java.version should result in false");
        }
    }

    /**
     * Provides a malformed version string that can cause parsing errors
     * (e.g., {@code NumberFormatException} or {@code ArrayIndexOutOfBoundsException}).
     * The method should handle the situation gracefully and return {@code false}.
     */
    @Test
    void whenMalformedVersionString_thenIsJDK7OrHigherIsFalse() {
        System.setProperty("java.version", "1..2");
        assertFalse(EnvUtil.isJDK7OrHigher(), "Malformed version \"1..2\" should be treated as unknown and return false");
    }
}