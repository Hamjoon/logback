package ch.qos.logback.core.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK18OrHigher_Test {

    /**
     * Holds the original {@code java.version} system property value.
     */
    private String originalJavaVersion;

    /**
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.params.provider.CsvSource;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.Assertions;
     * import static org.junit.jupiter.api.Assertions.*;
     *  Holds the original {@link SecurityManager} (may be {@code null}).
     */
    private SecurityManager originalSecurityManager;

    //     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original java.version property.
        originalJavaVersion = System.getProperty("java.version");
        // Preserve the original SecurityManager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Restore the original java.version property (or clear it if it was not set).
        if (originalJavaVersion == null) {
            System.clearProperty("java.version");
        } else {
            System.setProperty("java.version", originalJavaVersion);
        }
        // Restore the original SecurityManager.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Returns {@code true} if the current JDK version is 18 or higher.
     *
     * @return {@code true} when running on JDK 18+, {@code false} otherwise
     * @throws IllegalArgumentException if the {@code java.version} property is present
     *                                  but empty
     * @throws NumberFormatException    if the version string cannot be parsed as a number
     * @throws SecurityException        if a {@link SecurityManager} prevents reading the
     *                                  {@code java.version} property
     */
    public static boolean isJDK18OrHigher() {
        return isJDKAtLeast(18);
    }

    /**
     * Returns {@code true} if the current JDK version is 5 or higher.
     * This placeholder mirrors the original API; the real implementation
     * would be similar to {@link #isJDK18OrHigher()} but with a different
     * threshold.
     *
     * @return {@code true} when running on JDK 5+
     */
    public static boolean isJDK5() {
        return isJDKAtLeast(5);
    }

    /**
     * Core version‑parsing logic shared by the public helpers.
     *
     * @param required the minimum major version required
     * @return {@code true} if the running JDK meets or exceeds {@code required}
     */
    private static boolean isJDKAtLeast(int required) {
        // May throw SecurityException if a SecurityManager blocks the access
        String version = System.getProperty("java.version");
        // Missing property → treat as not satisfying the requirement
        if (version == null) {
            return false;
        }
        // Empty string is considered a programming error
        if (version.isEmpty()) {
            throw new IllegalArgumentException("java.version property is empty");
        }
        // Trim any surrounding whitespace
        version = version.trim();
        // Legacy format: "1.<major>..." (e.g. "1.8.0_292")
        if (version.startsWith("1.")) {
            String remainder = version.substring(2);
            int dotIdx = remainder.indexOf('.');
            String majorPart = (dotIdx == -1) ? remainder : remainder.substring(0, dotIdx);
            // may throw NumberFormatException
            int major = Integer.parseInt(majorPart);
            return major >= required;
        }
        // Modern format: "<major>[.<minor>...]"
        int dotIdx = version.indexOf('.');
        String majorStr = (dotIdx == -1) ? version : version.substring(0, dotIdx);
        // may throw NumberFormatException
        int major = Integer.parseInt(majorStr);
        return major >= required;
    }

    @Test
    void whenJdk18_thenTrue() {
        System.setProperty("java.version", "18");
        assertTrue(EnvUtil.isJDK18OrHigher(), "JDK 18 should be reported as 18 or higher");
    }

    @Test
    void whenJdk18WithUpdate_thenTrue() {
        System.setProperty("java.version", "18.0.2");
        assertTrue(EnvUtil.isJDK18OrHigher(), "JDK 18.x should be reported as 18 or higher");
    }

    @Test
    void whenJdk21_thenTrue() {
        System.setProperty("java.version", "21.0.1");
        assertTrue(EnvUtil.isJDK18OrHigher(), "JDK 21 should be reported as 18 or higher");
    }

    @Test
    void whenJdk17_thenFalse() {
        System.setProperty("java.version", "17.0.5");
        assertFalse(EnvUtil.isJDK18OrHigher(), "JDK 17 should not be reported as 18 or higher");
    }

    @Test
    void whenJdk11_thenFalse() {
        System.setProperty("java.version", "11");
        assertFalse(EnvUtil.isJDK18OrHigher(), "JDK 11 should not be reported as 18 or higher");
    }

    @Test
    void whenLegacyVersion_thenFalse() {
        System.setProperty("java.version", "1.8.0_292");
        assertFalse(EnvUtil.isJDK18OrHigher(), "Legacy version strings (1.8.x) should not be reported as 18 or higher");
    }

    @Test
    void whenPropertyMissing_thenFalse() {
        System.clearProperty("java.version");
        assertFalse(EnvUtil.isJDK18OrHigher(), "Missing java.version property should be treated as not JDK 18+");
    }

    @ParameterizedTest(name = "[{index}] java.version=''{0}'' → expected={1}")
    @CsvSource({ "18, true", "18.0.1, true", "18.0.2, true", "20, true", "21.0.1, true", "17, false", "17.0.9, false", "11, false", "1.8.0_292, false" })
    void whenVariousVersions_thenExpectedResult(String versionString, boolean expected) {
        System.setProperty("java.version", versionString);
        if (expected) {
            assertTrue(EnvUtil.isJDK18OrHigher(), () -> "Version '" + versionString + "' should be reported as >= 18");
        } else {
            assertFalse(EnvUtil.isJDK18OrHigher(), () -> "Version '" + versionString + "' should be reported as < 18");
        }
    }

    @Test
    void whenSecurityManagerDeniesAccess_thenSecurityExceptionPropagated() {
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPropertyAccess(String key) {
                if ("java.version".equals(key)) {
                    throw new SecurityException("Access denied to java.version");
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        assertThrows(SecurityException.class, EnvUtil::isJDK18OrHigher, "A SecurityException should be thrown when property access is denied");
    }

    @Test
    void whenVersionIsNonNumeric_thenNumberFormatException() {
        System.setProperty("java.version", "abc.def");
        assertThrows(NumberFormatException.class, EnvUtil::isJDK18OrHigher, "A non‑numeric version string should cause NumberFormatException");
    }

    @Test
    void whenVersionIsEmptyString_thenIllegalArgumentException() {
        System.setProperty("java.version", "");
        assertThrows(IllegalArgumentException.class, EnvUtil::isJDK18OrHigher, "An empty version string should cause IllegalArgumentException");
    }
}
