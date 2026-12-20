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
class EnvUtil_isJDK16OrHigher_Test {

    /**
     * Holds the original {@code java.version} system property so we can restore it after each test.
     */
    private String savedVersion;

    /**
     * Holds the original {@code SecurityManager} (if any) so we can restore it after the security‑exception test.
     */
    private SecurityManager savedSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original value before we start mutating it.
        savedVersion = System.getProperty("java.version");
        savedSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original java.version value.
        if (savedVersion != null) {
            System.setProperty("java.version", savedVersion);
        } else {
            System.clearProperty("java.version");
        }
        // Restore the original SecurityManager (if we replaced it).
        System.setSecurityManager(savedSecurityManager);
    }

    /**
     * Provides a stream of version strings together with the expected boolean result.
     * The description is used only for readability in the test name.
     */
    private static Stream<Arguments> versionProvider() {
        return Stream.of(// equal to 16 (numeric)
        Arguments.of("16", true, "Exact JDK 16"), Arguments.of("16.0.1", true, "JDK 16.0.1 (patch level)"), // greater than 16
        Arguments.of("17", true, "JDK 17"), Arguments.of("17.0.2", true, "JDK 17.0.2"), Arguments.of("20.0.1", true, "JDK 20.0.1"), // lower than 16
        Arguments.of("15", false, "JDK 15"), Arguments.of("15.0.2", false, "JDK 15.0.2"), // malformed strings
        Arguments.of("1.8.0_345", false, "Legacy 1.8 style string"), Arguments.of("abc", false, "Completely non‑numeric string"), // null property (represented by a special marker)
        Arguments.of(null, false, "Missing java.version property"));
    }

    @Test
    void whenJDK15_thenIsJDK16OrHigherReturnsFalse() {
        System.setProperty("java.version", "15.0.2");
        assertFalse(EnvUtil.isJDK16OrHigher(), "JDK 15 should not be considered 16 or higher");
    }

    @Test
    void whenJDK16_thenIsJDK16OrHigherReturnsTrue() {
        System.setProperty("java.version", "16");
        assertTrue(EnvUtil.isJDK16OrHigher(), "JDK 16 should be considered 16 or higher");
    }

    @Test
    void whenJDK16_0_1_thenIsJDK16OrHigherReturnsTrue() {
        System.setProperty("java.version", "16.0.1");
        assertTrue(EnvUtil.isJDK16OrHigher(), "JDK 16.0.1 should be considered 16 or higher");
    }

    @Test
    void whenJDK17_thenIsJDK16OrHigherReturnsTrue() {
        System.setProperty("java.version", "17.0.3");
        assertTrue(EnvUtil.isJDK16OrHigher(), "JDK 17 should be considered 16 or higher");
    }

    @Test
    void whenJDK11_thenIsJDK16OrHigherReturnsFalse() {
        System.setProperty("java.version", "11.0.20");
        assertFalse(EnvUtil.isJDK16OrHigher(), "JDK 11 should not be considered 16 or higher");
    }

    @Test
    void whenLegacyVersionString_thenIsJDK16OrHigherReturnsFalse() {
        // Legacy “1.x” style strings – JDK 1.8 is actually version 8.
        System.setProperty("java.version", "1.8.0_345");
        assertFalse(EnvUtil.isJDK16OrHigher(), "Legacy JDK 1.8 should not be considered 16 or higher");
    }

    @ParameterizedTest(name = "[{index}] {2} → expected {1}")
    @MethodSource("versionProvider")
    void branchCoverageTests(String versionString, boolean expected, String description) {
        // Arrange: set or clear the system property according to the test data.
        if (versionString == null) {
            System.clearProperty("java.version");
        } else {
            System.setProperty("java.version", versionString);
        }
        // Act & Assert
        if (expected) {
            assertTrue(EnvUtil.isJDK16OrHigher(), () -> "Version \"" + versionString + "\" (" + description + ") should be considered 16 or higher");
        } else {
            assertFalse(EnvUtil.isJDK16OrHigher(), () -> "Version \"" + versionString + "\" (" + description + ") should NOT be considered 16 or higher");
        }
    }

    @Test
    void whenSecurityManagerDeniesAccess_thenIsJDK16OrHigherPropagatesSecurityException() {
        // Arrange: install a SecurityManager that throws for reading "java.version".
        SecurityManager restrictiveSM = new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else.
            }

            @Override
            public void checkPropertyAccess(String key) {
                if ("java.version".equals(key)) {
                    throw new SecurityException("Access to java.version is denied");
                }
            }
        };
        System.setSecurityManager(restrictiveSM);
        // Act & Assert: the method should propagate the SecurityException.
        SecurityException thrown = assertThrows(SecurityException.class, EnvUtil::isJDK16OrHigher, "Expected a SecurityException when a SecurityManager blocks access to java.version");
        assertEquals("Access to java.version is denied", thrown.getMessage());
    }
}
