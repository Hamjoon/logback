package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.security.Permission;

class EnvUtil_isJDK5_Test {

    /**
     * Holds the original {@code java.version} system property value.
     */
    private String originalJavaVersion;

    /**
     * Save the current system property before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        originalJavaVersion = System.getProperty("java.version");
    }

    /**
     * Restore the system property after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
        // Ensure any custom SecurityManager is cleared after each test
        System.setSecurityManager(null);
    }

    @Test
    void whenJavaVersionIs1_4_thenIsJDK5ReturnsFalse() {
        System.setProperty("java.version", "1.4.xx");
        assertFalse(EnvUtil.isJDK5(), "Java 1.4 should not be considered JDK5 or higher");
    }

    @Test
    void whenJavaVersionIs1_5_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "1.5");
        assertTrue(EnvUtil.isJDK5(), "Java 1.5 must be recognised as JDK5");
    }

    @Test
    void whenJavaVersionIs1_5WithSuffix_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "1.5.xx");
        assertTrue(EnvUtil.isJDK5(), "Java 1.5.xx must be recognised as JDK5");
    }

    @Test
    void whenJavaVersionIs1_6_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "1.6.xx");
        assertTrue(EnvUtil.isJDK5(), "Java 1.6 must also be recognised as JDK5 (or higher)");
    }

    @Test
    void whenJavaVersionIs1_7_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "1.7.xx");
        assertTrue(EnvUtil.isJDK5(), "Java 1.7 must also be recognised as JDK5 (or higher)");
    }

    @Test
    void whenJavaVersionIs1_8_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "1.8.xx");
        assertTrue(EnvUtil.isJDK5(), "Java 1.8 must also be recognised as JDK5 (or higher)");
    }

    @Test
    void whenJavaVersionIs9_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "9");
        assertTrue(EnvUtil.isJDK5(), "Java 9 must also be recognised as JDK5 (or higher)");
    }

    @Test
    void whenJavaVersionIs9WithSuffix_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "9.xx");
        assertTrue(EnvUtil.isJDK5(), "Java 9.xx must also be recognised as JDK5 (or higher)");
    }

    @Test
    void whenJavaVersionIs18_3Plus_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "18.3+xx");
        assertTrue(EnvUtil.isJDK5(), "Java 18.3+xx must also be recognised as JDK5 (or higher)");
    }

    @Test
    void whenJavaVersionIsFutureRelease_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "30.0.0");
        assertTrue(EnvUtil.isJDK5(), "Future Java versions should still be recognised as JDK5 or higher");
    }

    /**
     * Covers the detection scenarios described in the JSON test definition:
     * <ul>
     *   <li>Exact JDK5 and newer versions → {@code true}</li>
     *   <li>Older versions (<5) → {@code false}</li>
     *   <li>Malformed version strings → {@code false}</li>
     *   <li>Missing system property → {@code false}</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] java.version=''{0}'' → expected={1}")
    @CsvSource({ // exact JDK5 variants
    "'5', true", "'5.0', true", // newer versions
    "'6', true", "'11.0.2', true", "'17', true", // older versions
    "'4', false", "'4.9', false", // malformed strings
    "'invalid_version', false", // null handling – we cannot pass null directly in CsvSource,
    // so we treat an empty string as a signal to clear the property.
    "'', false" })
    void detectionScenarios(String versionString, boolean expected) {
        if (versionString.isEmpty()) {
            // Simulate missing property
            System.clearProperty("java.version");
        } else {
            System.setProperty("java.version", versionString);
        }
        assertEquals(expected, EnvUtil.isJDK5(), () -> "java.version='" + versionString + "' should yield " + expected);
    }

    /**
     * Verifies that a {@link SecurityException} thrown while reading the
     * {@code java.version} system property propagates out of {@code isJDK5()}.
     */
    @Test
    void whenSecurityManagerDeniesAccess_thenIsJDK5PropagatesSecurityException() {
        // Install a SecurityManager that denies read access to "java.version"
        SecurityManager restrictiveSM = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                if ("java.version".equals(key)) {
                    throw new SecurityException("Access to java.version denied");
                }
            }
        };
        System.setSecurityManager(restrictiveSM);
        SecurityException thrown = assertThrows(SecurityException.class, EnvUtil::isJDK5, "Expected isJDK5() to propagate SecurityException when property access is denied");
        assertTrue(thrown.getMessage().contains("java.version"), "Exception message should mention the denied property");
    }
}
