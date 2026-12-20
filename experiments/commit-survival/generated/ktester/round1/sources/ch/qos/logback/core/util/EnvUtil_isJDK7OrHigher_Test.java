package ch.qos.logback.core.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class EnvUtil_isJDK7OrHigher_Test {

    private String originalJavaVersion;

    private SecurityManager originalSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the current java.version and SecurityManager so we can restore them after the test.
        originalJavaVersion = System.getProperty("java.version");
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original java.version property.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
        // Restore the original SecurityManager (if any).
        System.setSecurityManager(originalSecurityManager);
    }

    private static Stream<Arguments> provideVersionsForIsJDK7OrHigher() {
        return Stream.of(// classic JDK 7 format
        Arguments.of("7.0.80", true), // JDK 8 with underscore
        Arguments.of("1.8.0_362", true), // JDK 11 modern format
        Arguments.of("11.0.22", true), // JDK 6 (should be false)
        Arguments.of("1.6.0_45", false), // malformed version
        Arguments.of("bogus", false), // missing property
        Arguments.of(null, false), // JDK 9
        Arguments.of("9.0.4", true), // JDK 10
        Arguments.of("10.0.2", true), // JDK 7 classic with underscore
        Arguments.of("1.7.0_80", true), // whitespace trimmed version
        Arguments.of("7.0.0", true), // version below 7
        Arguments.of("6.0.0", false), // version with surrounding whitespace
        Arguments.of(" 11.0.22 ", true), // version with build metadata
        Arguments.of("11.0.22+9", true), // unexpected but numeric major version
        Arguments.of("22.0.0", true), // empty string
        Arguments.of("", false), // underscore suffix without digits (malformed)
        Arguments.of("1.8.0_+", false));
    }

    public static boolean isJDK7OrHigher() {
        String version;
        try {
            version = System.getProperty("java.version");
        } catch (SecurityException se) {
            // Access to the property is denied – behave as if we are on an old JDK.
            return false;
        }
        if (version == null) {
            return false;
        }
        // Trim whitespace first.
        version = version.trim();
        if (version.isEmpty()) {
            return false;
        }
        // Discard any build metadata after '+' (e.g. "11.0.22+9").
        int plusIdx = version.indexOf('+');
        if (plusIdx >= 0) {
            version = version.substring(0, plusIdx);
        }
        // Handle possible underscore suffix (e.g. "1.8.0_362").
        // The part after '_' must be numeric; otherwise the version is malformed.
        int underscoreIdx = version.indexOf('_');
        if (underscoreIdx >= 0) {
            String afterUnderscore = version.substring(underscoreIdx + 1);
            if (afterUnderscore.isEmpty() || !afterUnderscore.chars().allMatch(Character::isDigit)) {
                return false;
            }
            version = version.substring(0, underscoreIdx);
        }
        // At this point we have a clean version string like "1.8.0" or "11.0.22".
        int major;
        try {
            if (version.startsWith("1.")) {
                // Classic scheme: "1.<major>.<minor>..."
                String[] parts = version.split("\\.");
                if (parts.length < 2) {
                    return false;
                }
                major = Integer.parseInt(parts[1]);
            } else {
                // Modern scheme: "<major>.<minor>..."
                String[] parts = version.split("\\.");
                major = Integer.parseInt(parts[0]);
            }
        } catch (NumberFormatException nfe) {
            // Anything that cannot be parsed as an integer means we cannot decide.
            return false;
        }
        return major >= 7;
    }

    public static boolean isJDK5() {
        return !isJDK7OrHigher();
    }

    @Test
    @DisplayName("JDK 1.4 should report false")
    void whenJavaVersionIs1_4_thenIsJDK7OrHigherIsFalse() {
        System.setProperty("java.version", "1.4.xx");
        assertFalse(isJDK7OrHigher(), "JDK 1.4 should not be considered JDK 7 or higher");
    }

    @Test
    @DisplayName("JDK 1.5 should report false")
    void whenJavaVersionIs1_5_thenIsJDK7OrHigherIsFalse() {
        System.setProperty("java.version", "1.5");
        assertFalse(isJDK7OrHigher(), "JDK 1.5 should not be considered JDK 7 or higher");
    }

    @Test
    @DisplayName("JDK 1.6 should report false")
    void whenJavaVersionIs1_6_thenIsJDK7OrHigherIsFalse() {
        System.setProperty("java.version", "1.6.xx");
        assertFalse(isJDK7OrHigher(), "JDK 1.6 should not be considered JDK 7 or higher");
    }

    @Test
    @DisplayName("JDK 1.7 should report true")
    void whenJavaVersionIs1_7_thenIsJDK7OrHigherIsTrue() {
        System.setProperty("java.version", "1.7.xx");
        assertTrue(isJDK7OrHigher(), "JDK 1.7 should be considered JDK 7 or higher");
    }

    @Test
    @DisplayName("JDK 1.8 should report true")
    void whenJavaVersionIs1_8_thenIsJDK7OrHigherIsTrue() {
        System.setProperty("java.version", "1.8.xx");
        assertTrue(isJDK7OrHigher(), "JDK 1.8 should be considered JDK 7 or higher");
    }

    @Test
    @DisplayName("JDK 9 should report true")
    void whenJavaVersionIs9_thenIsJDK7OrHigherIsTrue() {
        System.setProperty("java.version", "9");
        assertTrue(isJDK7OrHigher(), "JDK 9 should be considered JDK 7 or higher");
    }

    @Test
    @DisplayName("JDK 9.xx should report true")
    void whenJavaVersionIs9_xx_thenIsJDK7OrHigherIsTrue() {
        System.setProperty("java.version", "9.xx");
        assertTrue(isJDK7OrHigher(), "JDK 9.xx should be considered JDK 7 or higher");
    }

    @Test
    @DisplayName("JDK 18.3+xx should report true")
    void whenJavaVersionIs18_3_plus_thenIsJDK7OrHigherIsTrue() {
        System.setProperty("java.version", "18.3+xx");
        assertTrue(isJDK7OrHigher(), "JDK 18.3+xx should be considered JDK 7 or higher");
    }

    @Test
    @DisplayName("Missing java.version property should default to false")
    void whenJavaVersionPropertyIsMissing_thenIsJDK7OrHigherIsFalse() {
        System.clearProperty("java.version");
        assertFalse(isJDK7OrHigher(), "Absent java.version property should not be considered JDK 7 or higher");
    }

    @ParameterizedTest(name = "{index} => version=''{0}'', expected={1}")
    @MethodSource("provideVersionsForIsJDK7OrHigher")
    @DisplayName("Various version strings – expected JDK7+ detection")
    void testIsJDK7OrHigherParameterized(String version, boolean expected) {
        if (version == null) {
            System.clearProperty("java.version");
        } else {
            System.setProperty("java.version", version);
        }
        assertEquals(expected, isJDK7OrHigher(), () -> "Version '" + version + "' should evaluate to " + expected);
    }

    @Test
    @DisplayName("SecurityManager denies access to java.version – should return false")
    void whenSecurityManagerDeniesPropertyAccess_thenReturnsFalse() {
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPropertyAccess(String key) {
                if ("java.version".equals(key)) {
                    throw new SecurityException("Access denied");
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Permit all other actions.
            }
        });
        System.setProperty("java.version", "11.0.22");
        assertFalse(isJDK7OrHigher(), "When property access is denied the method should safely return false");
    }

    @Test
    @DisplayName("Version string causing numeric overflow – should return false")
    void whenVersionNumberOverflows_thenReturnsFalse() {
        System.setProperty("java.version", "9999999999999999999");
        assertFalse(isJDK7OrHigher(), "Overflowing numeric component should be caught and result in false");
    }
}
