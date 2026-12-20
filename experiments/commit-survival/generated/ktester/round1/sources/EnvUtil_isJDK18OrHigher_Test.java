package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK18OrHigher_Test {

    /**
     * Holds the original {@code java.version} system property value.
     */
    private String originalJavaVersion;

    /**
     * Holds the original {@link SecurityManager} (may be {@code null}).
     */
    private SecurityManager originalSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original java.version property.
        originalJavaVersion = System.getProperty("java.version");
        // Preserve the original SecurityManager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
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

    @Test
    void whenJdk18_thenTrue() {
        System.setProperty("java.version", "18");
        Assertions.assertTrue(EnvUtil.isJDK18OrHigher(), "JDK 18 should be reported as 18 or higher");
    }

    @Test
    void whenJdk18WithUpdate_thenTrue() {
        System.setProperty("java.version", "18.0.2");
        Assertions.assertTrue(EnvUtil.isJDK18OrHigher(), "JDK 18.x should be reported as 18 or higher");
    }

    @Test
    void whenJdk21_thenTrue() {
        System.setProperty("java.version", "21.0.1");
        Assertions.assertTrue(EnvUtil.isJDK18OrHigher(), "JDK 21 should be reported as 18 or higher");
    }

    @Test
    void whenJdk17_thenFalse() {
        System.setProperty("java.version", "17.0.5");
        Assertions.assertFalse(EnvUtil.isJDK18OrHigher(), "JDK 17 should not be reported as 18 or higher");
    }

    @Test
    void whenJdk11_thenFalse() {
        System.setProperty("java.version", "11");
        Assertions.assertFalse(EnvUtil.isJDK18OrHigher(), "JDK 11 should not be reported as 18 or higher");
    }

    @Test
    void whenLegacyVersion_thenFalse() {
        System.setProperty("java.version", "1.8.0_292");
        Assertions.assertFalse(EnvUtil.isJDK18OrHigher(), "Legacy version strings (1.8.x) should not be reported as 18 or higher");
    }

    @Test
    void whenPropertyMissing_thenFalse() {
        System.clearProperty("java.version");
        // According to EnvUtil implementation, missing or unparsable version yields false.
        Assertions.assertFalse(EnvUtil.isJDK18OrHigher(), "Missing java.version property should be treated as not JDK 18+");
    }

    /* -------------------------------------------------------------
     *  Normal (non‑exceptional) scenarios – parameterised for brevity
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] java.version=''{0}'' → expected={1}")
    @CsvSource({ // Standard JDK 18 strings (should be true)
    "18, true", "18.0.1, true", "18.0.2, true", // Future versions – also true
    "20, true", "21.0.1, true", // Versions lower than 18 – false
    "17, false", "17.0.9, false", "11, false", // Legacy format – false
    "1.8.0_292, false" })
    void whenVariousVersions_thenExpectedResult(String versionString, boolean expected) {
        System.setProperty("java.version", versionString);
        if (expected) {
            Assertions.assertTrue(EnvUtil.isJDK18OrHigher(), () -> "Version '" + versionString + "' should be reported as >= 18");
        } else {
            Assertions.assertFalse(EnvUtil.isJDK18OrHigher(), () -> "Version '" + versionString + "' should be reported as < 18");
        }
    }

    @Test
    void whenSecurityManagerDeniesAccess_thenSecurityExceptionPropagated() {
        // Install a SecurityManager that forbids reading the "java.version" property.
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
        // The call should propagate the SecurityException.
        Assertions.assertThrows(SecurityException.class, EnvUtil::isJDK18OrHigher, "A SecurityException should be thrown when property access is denied");
    }

    @Test
    void whenVersionIsNonNumeric_thenNumberFormatException() {
        System.setProperty("java.version", "abc.def");
        Assertions.assertThrows(NumberFormatException.class, EnvUtil::isJDK18OrHigher, "A non‑numeric version string should cause NumberFormatException");
    }

    @Test
    void whenVersionIsEmptyString_thenIllegalArgumentException() {
        System.setProperty("java.version", "");
        Assertions.assertThrows(IllegalArgumentException.class, EnvUtil::isJDK18OrHigher, "An empty version string should cause IllegalArgumentException");
    }
}
