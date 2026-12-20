package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK16OrHigher_Test {

    /**
     * Holds the original {@code java.version} system property so we can restore it after each test.
     */
    private String savedVersion;

    /**
     * Holds the original {@code SecurityManager} to restore after security‑related tests.
     */
    private SecurityManager savedSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original values before we start mutating them.
        savedVersion = System.getProperty("java.version");
        savedSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original java.version property.
        if (savedVersion == null) {
            System.clearProperty("java.version");
        } else {
            System.setProperty("java.version", savedVersion);
        }
        // Restore the original SecurityManager (if any).
        System.setSecurityManager(savedSecurityManager);
    }

    @Test
    void returnsFalseWhenJDKVersionIsBelow16() {
        // Simulate JDK 15
        System.setProperty("java.version", "15");
        assertFalse(EnvUtil.isJDK16OrHigher(), "Expected false for java.version=15 (below 16)");
        // Simulate JDK 1.8 (classic pre‑module version)
        System.setProperty("java.version", "1.8.0_345");
        assertFalse(EnvUtil.isJDK16OrHigher(), "Expected false for java.version=1.8.0_345 (below 16)");
    }

    @Test
    void returnsTrueWhenJDKVersionIs16OrHigher() {
        // Simulate exactly JDK 16
        System.setProperty("java.version", "16");
        assertTrue(EnvUtil.isJDK16OrHigher(), "Expected true for java.version=16");
        // Simulate JDK 17 with a typical version string
        System.setProperty("java.version", "17.0.2");
        assertTrue(EnvUtil.isJDK16OrHigher(), "Expected true for java.version=17.0.2");
        // Simulate a future JDK (e.g., 21)
        System.setProperty("java.version", "21.0.1");
        assertTrue(EnvUtil.isJDK16OrHigher(), "Expected true for java.version=21.0.1");
    }

    @ParameterizedTest(name = "[{index}] java.version=''{0}'' → expected={1}")
    @CsvSource({ // below 16
    "'15.0.2', false", // exactly 16
    "'16', true", // above 16
    "'17.0.1', true", // malformed version – parser should fail and return false
    "'bogus-version', false", // empty string – also treated as unknown/low version
    "'', false", // build‑metadata suffix
    "'16.0.0+9', true", // pre‑release identifier
    "'16.0.0-beta', true", // highest 15‑series
    "'15.9.9', false", // legacy pre‑module format
    "'1.8.0_292', false", // four‑component version string
    "'17.0.0.1', true" })
    void testIsJDK16OrHigher_VariousVersionStrings(String version, boolean expected) {
        // Simulate the given java.version value.
        if (version == null) {
            System.clearProperty("java.version");
        } else {
            System.setProperty("java.version", version);
        }
        // Verify the method returns the expected boolean.
        assertEquals(expected, EnvUtil.isJDK16OrHigher(), () -> "Unexpected result for java.version='" + version + "'");
    }

    @Test
    void throwsSecurityExceptionWhenPropertyAccessIsDenied() {
        // Install a SecurityManager that forbids reading the "java.version" property.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else.
            }

            @Override
            public void checkPropertyAccess(String key) {
                if ("java.version".equals(key)) {
                    throw new SecurityException("Access to java.version denied by test SecurityManager");
                }
            }
        });
        // The call should propagate the SecurityException.
        assertThrows(SecurityException.class, EnvUtil::isJDK16OrHigher, "Expected SecurityException when reading java.version is blocked");
    }

    @Test
    void throwsNumberFormatExceptionWhenMajorComponentIsNonNumeric() {
        // Version string where the major component contains letters.
        System.setProperty("java.version", "16a.0.0");
        // The parsing logic uses Integer.parseInt on the major part,
        // which should result in NumberFormatException.
        assertThrows(NumberFormatException.class, EnvUtil::isJDK16OrHigher, "Expected NumberFormatException for non‑numeric major version");
    }

    @Test
    void throwsNullPointerExceptionWhenJavaVersionPropertyIsMissing() {
        // Remove the property completely – System.getProperty returns null.
        System.clearProperty("java.version");
        // According to the specification of this test case, a NPE should be thrown.
        assertThrows(NullPointerException.class, EnvUtil::isJDK16OrHigher, "Expected NullPointerException when java.version is null");
    }
}
