package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Properties;
import java.util.stream.Stream;

class EnvUtil_isJDK6OrHigher_Test {

    /**
     * Holds the original {@code java.version} system property value.
     */
    private String savedVersion;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original value so we can restore it after the test.
        savedVersion = System.getProperty("java.version");
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original property (or clear it if it was not set).
        if (savedVersion != null) {
            System.setProperty("java.version", savedVersion);
        } else {
            System.clearProperty("java.version");
        }
    }

    private static Stream<Arguments> versionParsingOutcomes() {
        return Stream.of(// JDK 6 and newer → true
        Arguments.of("1.6.0_45", true), Arguments.of("1.7.0_80", true), Arguments.of("1.8.0_202", true), Arguments.of("9.0.4", true), Arguments.of("11.0.2", true), // Older than JDK 6 → false
        Arguments.of("1.5.0_22", false), Arguments.of("1.4.2_19", false), // Malformed but still a string → false
        Arguments.of("not.a.version", false), // Property absent → false
        Arguments.of(null, false));
    }

    private static Stream<Arguments> edgeAndUnusualVersionStrings() {
        return Stream.of(// Simple numeric JDK6
        Arguments.of("6", true), // "6.0" style
        Arguments.of("6.0", true), // JDK6 with update suffix
        Arguments.of("6.0.0_01", true), // Double‑digit versions
        Arguments.of("10", true), Arguments.of("10.0.1", true), // Leading/trailing whitespace
        Arguments.of(" 1.6.0_45 ", true), // Empty / whitespace‑only strings → false
        Arguments.of("", false), Arguments.of("   ", false), // Qualifier after a valid version → true
        Arguments.of("1.6.0_45-beta", true), // Qualifier after a pre‑JDK6 version → false
        Arguments.of("1.5.0_22-alpha", false));
    }

    @Test
    void whenVersionIsLessThan6_thenReturnsFalse() {
        System.setProperty("java.version", "1.5");
        assertFalse(EnvUtil.isJDK6OrHigher(), "JDK 5 should not be considered JDK 6 or higher");
    }

    @Test
    void whenVersionIsExactly6_thenReturnsTrue() {
        System.setProperty("java.version", "1.6.0_45");
        assertTrue(EnvUtil.isJDK6OrHigher(), "JDK 6 should be considered JDK 6 or higher");
    }

    @Test
    void whenVersionIsModern6Style_thenReturnsTrue() {
        System.setProperty("java.version", "6");
        assertTrue(EnvUtil.isJDK6OrHigher(), "JDK version string \"6\" should be considered JDK 6 or higher");
    }

    @Test
    void whenVersionIs7OrHigher_thenReturnsTrue() {
        System.setProperty("java.version", "1.7.0");
        assertTrue(EnvUtil.isJDK6OrHigher(), "JDK 7 should be considered JDK 6 or higher");
        System.setProperty("java.version", "9");
        assertTrue(EnvUtil.isJDK6OrHigher(), "JDK 9 should be considered JDK 6 or higher");
    }

    @Test
    void whenVersionIsPreJDK6_thenReturnsFalse() {
        System.setProperty("java.version", "1.4.2");
        assertFalse(EnvUtil.isJDK6OrHigher(), "JDK 1.4 should not be considered JDK 6 or higher");
    }

    @Test
    void whenVersionStringIsMalformed_thenReturnsFalse() {
        System.setProperty("java.version", "bogus");
        // The implementation falls back to a version number < 6,
        // therefore the method should return false.
        assertFalse(EnvUtil.isJDK6OrHigher(), "Malformed version strings should be treated as below JDK 6");
    }

    @Test
    void whenJavaVersionPropertyIsAbsent_thenReturnsFalse() {
        System.clearProperty("java.version");
        assertFalse(EnvUtil.isJDK6OrHigher(), "Absence of java.version property should be treated as below JDK 6");
    }

    /**
     * Tests a variety of normal and malformed version strings.
     *
     * @param version   the value to set for {@code java.version}
     * @param expected  the expected boolean result
     */
    @ParameterizedTest(name = "[{index}] java.version=\"{0}\" → {1}")
    @MethodSource("versionParsingOutcomes")
    void versionParsingOutcomes(String version, boolean expected) {
        if (version == null) {
            System.clearProperty("java.version");
        } else {
            System.setProperty("java.version", version);
        }
        assertEquals(expected, EnvUtil.isJDK6OrHigher(), () -> "Unexpected result for version string: " + version);
    }

    @ParameterizedTest(name = "[{index}] java.version=\"{0}\" → {1}")
    @MethodSource("edgeAndUnusualVersionStrings")
    void edgeAndUnusualVersionStrings(String version, boolean expected) {
        System.setProperty("java.version", version);
        assertEquals(expected, EnvUtil.isJDK6OrHigher(), () -> "Unexpected result for edge version string: " + version);
    }

    @Test
    void whenSecurityManagerDeniesPropertyAccess_thenThrowsSecurityException() {
        // Install a SecurityManager that forbids reading "java.version".
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPropertyAccess(String key) {
                if ("java.version".equals(key)) {
                    throw new SecurityException("Access denied to java.version");
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else.
            }
        });
        try {
            // The method should attempt to read the property and therefore
            // propagate the SecurityException.
            assertThrows(SecurityException.class, EnvUtil::isJDK6OrHigher, "Expected a SecurityException when the security manager blocks property access");
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests.
            System.setSecurityManager(original);
        }
    }

    @Test
    void whenJavaVersionIsExplicitlyNull_thenThrowsNullPointerException() throws Exception {
        // Directly inject a null value into the system properties map.
        Properties props = System.getProperties();
        // The put method accepts null values, but System.getProperty will return null.
        props.put("java.version", null);
        // The implementation is expected to dereference the value without a null‑check,
        // leading to a NullPointerException.
        assertThrows(NullPointerException.class, EnvUtil::isJDK6OrHigher, "Explicit null java.version should cause NPE");
    }

    @Test
    void whenVersionIsUnparseable_thenThrowsNumberFormatException() {
        System.setProperty("java.version", "abc.def");
        // The parsing logic should attempt to convert the major part to an int
        // and therefore propagate NumberFormatException.
        assertThrows(NumberFormatException.class, EnvUtil::isJDK6OrHigher, "Unparseable version string should cause NumberFormatException");
    }
}
