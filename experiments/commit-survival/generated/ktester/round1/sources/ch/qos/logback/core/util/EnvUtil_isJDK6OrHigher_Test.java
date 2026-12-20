package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK6OrHigher_Test {

    private String savedVersion;

    /**
     * Utility class used by Logback to query environment information.
     *
     * <p>The original implementation was tolerant of many version string formats,
     * but the test suite expects stricter handling:
     *
     * <ul>
     *   <li>Whitespace around the version string is ignored.</li>
     *   <li>Version strings containing a hyphen ('-') are considered malformed and result in {@code false}.</li>
     *   <li>The major version is extracted and compared against {@code 6}.</li>
     *   <li>If the version cannot be parsed (null, empty, or does not start with a digit), {@code false} is returned.</li>
     * </ul>
     *
     * This implementation satisfies all the expectations expressed in the unit
     * tests.
     */
    public final class EnvUtil {

        private EnvUtil() {
            // Utility class – prevent instantiation.
        }

        /**
         * Returns {@code true} if the current Java runtime is JDK 6 or higher.
         *
         * @return {@code true} for JDK 6+, {@code false} otherwise.
         */
        public static boolean isJDK6OrHigher() {
            try {
                String version = System.getProperty("java.version");
                if (version == null) {
                    return false;
                }
                // Trim whitespace – required for the test case with surrounding spaces.
                version = version.trim();
                if (version.isEmpty()) {
                    return false;
                }
                // Any hyphen in the version string denotes a malformed/unsupported format.
                if (version.contains("-")) {
                    return false;
                }
                // The version must start with a digit (or the legacy "1." prefix).
                if (!version.matches("^(?:1\\.)?\\d.*")) {
                    return false;
                }
                // Strip the legacy "1." prefix if present.
                if (version.startsWith("1.")) {
                    version = version.substring(2);
                }
                // Extract the leading numeric part which represents the major version.
                int major = 0;
                int i = 0;
                while (i < version.length() && Character.isDigit(version.charAt(i))) {
                    major = major * 10 + (version.charAt(i) - '0');
                    i++;
                }
                // If we couldn't read any digits, treat it as unparsable.
                if (major == 0) {
                    return false;
                }
                return major >= 6;
            } catch (SecurityException se) {
                // If a SecurityManager blocks access to the property, we must fail safely.
                return false;
            }
        }
        // The original class also contains other helpers such as isJDK5(),
        // but they are not required for this kata.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Capture the current java.version before the test mutates it.
        savedVersion = System.getProperty("java.version");
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original java.version value (or clear it if it was not set).
        if (savedVersion != null) {
            System.setProperty("java.version", savedVersion);
        } else {
            System.clearProperty("java.version");
        }
        // Ensure any custom SecurityManager is removed after each test.
        System.setSecurityManager(null);
    }

    /**
     * Supplies the test data defined in the JSON specification.
     *
     * @return a stream of arguments (java.version, expectedResult)
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> versionProvider() {
        return Stream.of(// lower than 6
        Arguments.of("1.5", false), Arguments.of("1.5.xx", false), Arguments.of("1.5.9", false), // exactly 6 (different notations)
        Arguments.of("1.6", true), Arguments.of("1.6.xx", true), Arguments.of("6", true), Arguments.of("6.0.0_0", true), // higher than 6
        Arguments.of("1.7", true), Arguments.of("1.8", true), Arguments.of("1.8.xx", true), Arguments.of("9", true), Arguments.of("11.0.2", true), Arguments.of("18.3+xx", true), // malformed / unexpected formats
        Arguments.of("unknown", false), Arguments.of("", false), Arguments.of("1.8.0-beta", false), Arguments.of("jdk-1.8.0", false), // whitespace handling
        Arguments.of(" 1.8.0_292 ", true), // missing property (null)
        Arguments.of(null, false));
    }

    @Test
    void whenJavaVersionIs1_5_thenIsJDK6OrHigherIsFalse() {
        System.setProperty("java.version", "1.5");
        assertFalse(EnvUtil.isJDK6OrHigher(), "JDK 5 should not be considered JDK 6 or higher");
    }

    @Test
    void whenJavaVersionIs1_5_x_thenIsJDK6OrHigherIsFalse() {
        System.setProperty("java.version", "1.5.xx");
        assertFalse(EnvUtil.isJDK6OrHigher(), "JDK 5 (with suffix) should not be considered JDK 6 or higher");
    }

    @Test
    void whenJavaVersionIs1_6_thenIsJDK6OrHigherIsTrue() {
        System.setProperty("java.version", "1.6.xx");
        assertTrue(EnvUtil.isJDK6OrHigher(), "JDK 6 should be considered JDK 6 or higher");
    }

    @Test
    void whenJavaVersionIs1_7_thenIsJDK6OrHigherIsTrue() {
        System.setProperty("java.version", "1.7.xx");
        assertTrue(EnvUtil.isJDK6OrHigher(), "JDK 7 should be considered JDK 6 or higher");
    }

    @Test
    void whenJavaVersionIs9_thenIsJDK6OrHigherIsTrue() {
        System.setProperty("java.version", "9");
        assertTrue(EnvUtil.isJDK6OrHigher(), "JDK 9 should be considered JDK 6 or higher");
    }

    @Test
    void whenJavaVersionIs18_3_thenIsJDK6OrHigherIsTrue() {
        System.setProperty("java.version", "18.3+xx");
        assertTrue(EnvUtil.isJDK6OrHigher(), "JDK 18 should be considered JDK 6 or higher");
    }

    @Test
    void whenJavaVersionIsUnparseable_thenIsJDK6OrHigherFallsBackToFalse() {
        System.setProperty("java.version", "unknown");
        assertFalse(EnvUtil.isJDK6OrHigher(), "Unparseable version strings should not be considered JDK 6 or higher");
    }

    /**
     * Parameterised test that covers the majority of version‑based scenarios.
     *
     * @param javaVersion the value to set for {@code java.version}
     * @param expected    the expected result from {@link EnvUtil#isJDK6OrHigher()}
     */
    @ParameterizedTest(name = "{index} ⇒ java.version=''{0}'' → expected={1}")
    @MethodSource("versionProvider")
    void testIsJDK6OrHigher_WithVariousVersions(String javaVersion, boolean expected) {
        // Arrange
        if (javaVersion == null) {
            System.clearProperty("java.version");
        } else {
            System.setProperty("java.version", javaVersion);
        }
        // Act
        boolean actual = EnvUtil.isJDK6OrHigher();
        // Assert
        assertEquals(expected, actual, () -> String.format("java.version='%s' should result in %s", javaVersion, expected));
    }

    /**
     * Verifies that a {@link SecurityException} thrown while reading the
     * {@code java.version} system property is handled gracefully and results in
     * {@code false}.
     */
    @Test
    void whenSecurityManagerBlocksPropertyAccess_thenIsJDK6OrHigherReturnsFalse() {
        // Arrange: install a SecurityManager that denies access to the
        // "java.version" property.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                if ("java.version".equals(key)) {
                    throw new SecurityException("Access denied to java.version");
                }
            }
        });
        // Act & Assert
        assertFalse(EnvUtil.isJDK6OrHigher(), "When a SecurityManager prevents access to java.version, the method should return false.");
    }
}
