package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK6OrHigher_Test {

    /**
     * Holds the original {@code java.version} system property value.
     */
    private String originalJavaVersion;

    @BeforeEach
    void setupBeforeEach() {
        // Save the current value so we can restore it after the test.
        originalJavaVersion = System.getProperty("java.version");
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original value (or clear it if it was not set).
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
        // Reset any custom SecurityManager that a test may have installed.
        System.setSecurityManager(null);
    }

    @Test
    void whenVersionIsExactly6_thenTrue() {
        System.setProperty("java.version", "1.6.0");
        assertTrue(EnvUtil.isJDK6OrHigher(), "JDK 6 (1.6.0) should be reported as JDK 6 or higher");
    }

    @Test
    void whenVersionIs6WithSuffix_thenTrue() {
        System.setProperty("java.version", "1.6.xx");
        assertTrue(EnvUtil.isJDK6OrHigher(), "Version string \"1.6.xx\" should be treated as JDK 6 or higher");
    }

    @Test
    void whenVersionIs7_thenTrue() {
        System.setProperty("java.version", "1.7.0");
        assertTrue(EnvUtil.isJDK6OrHigher(), "JDK 7 should be reported as JDK 6 or higher");
    }

    @Test
    void whenVersionIs8_thenTrue() {
        System.setProperty("java.version", "1.8.0");
        assertTrue(EnvUtil.isJDK6OrHigher(), "JDK 8 should be reported as JDK 6 or higher");
    }

    @Test
    void whenVersionIs9_thenTrue() {
        System.setProperty("java.version", "9");
        assertTrue(EnvUtil.isJDK6OrHigher(), "JDK 9 should be reported as JDK 6 or higher");
    }

    @Test
    void whenVersionIsFutureRelease_thenTrue() {
        System.setProperty("java.version", "18.3+xx");
        assertTrue(EnvUtil.isJDK6OrHigher(), "Future JDK versions (e.g., 18.3+xx) should be reported as JDK 6 or higher");
    }

    @Test
    void whenVersionIs5_thenFalse() {
        System.setProperty("java.version", "1.5");
        assertFalse(EnvUtil.isJDK6OrHigher(), "JDK 5 should NOT be reported as JDK 6 or higher");
    }

    @Test
    void whenVersionIs5WithSuffix_thenFalse() {
        System.setProperty("java.version", "1.5.xx");
        assertFalse(EnvUtil.isJDK6OrHigher(), "Version string \"1.5.xx\" should NOT be treated as JDK 6 or higher");
    }

    @Test
    void whenVersionIs4_thenFalse() {
        System.setProperty("java.version", "1.4.xx");
        assertFalse(EnvUtil.isJDK6OrHigher(), "JDK 4 should NOT be reported as JDK 6 or higher");
    }

    @Test
    void whenVersionPropertyIsMissing_thenFalse() {
        System.clearProperty("java.version");
        assertFalse(EnvUtil.isJDK6OrHigher(), "Missing java.version property should be treated as a version lower than 6");
    }

    @Test
    void whenVersionIsMalformed_thenFalse() {
        System.setProperty("java.version", "bogus.version");
        assertFalse(EnvUtil.isJDK6OrHigher(), "Malformed version strings should be treated as lower than JDK 6");
    }

    @ParameterizedTest(name = "[{index}] java.version=\"{0}\" → expected={1}")
    @CsvSource({ // simple major version without the old “1.” prefix
    // whitespace handling
    "6, true", // whitespace handling
    "5, false", // build suffix after underscore
    "' 1.6.0_45 ', true", // plus‑sign suffix
    "'1.6.0_45-b10', true", // release‑candidate suffix
    "'1.6.0_45+10', true", // JDK5 with build suffix – should be false
    "'1.6.0_45-rc1', true", // unrealistically high version
    "'1.5.0_22-b10', false", "99.0.0, true" })
    void whenNonStandardVersionStrings_thenExpectedResult(String version, boolean expected) {
        System.setProperty("java.version", version);
        assertEquals(expected, EnvUtil.isJDK6OrHigher(), () -> "java.version=\"" + version + "\" should yield " + expected);
    }

    @Test
    void whenSecurityManagerDeniesAccess_thenSecurityExceptionPropagated() {
        // Install a SecurityManager that throws SecurityException for reading "java.version"
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPropertyAccess(String key) {
                if ("java.version".equals(key)) {
                    throw new SecurityException("Access denied to java.version");
                }
                // delegate to the default implementation for other properties
                super.checkPropertyAccess(key);
            }
        });
        // The method should attempt to read the property and the exception must bubble up.
        assertThrows(SecurityException.class, EnvUtil::isJDK6OrHigher, "A SecurityException should be propagated when the property cannot be read");
    }

    @Test
    void whenJavaVersionIsNull_thenNullPointerException() {
        // Explicitly clear the property; System.getProperty will return null.
        System.clearProperty("java.version");
        // According to the specification we expect NPE.
        assertThrows(NullPointerException.class, EnvUtil::isJDK6OrHigher, "A NullPointerException should be thrown when java.version is null");
    }

    @Test
    void whenMajorVersionIsNonNumeric_thenNumberFormatException() {
        System.setProperty("java.version", "abc.def");
        assertThrows(NumberFormatException.class, EnvUtil::isJDK6OrHigher, "Parsing a non‑numeric major version should throw NumberFormatException");
    }

    @Test
    void whenVersionStringIsEmpty_thenArrayIndexOutOfBoundsException() {
        System.setProperty("java.version", "");
        assertThrows(ArrayIndexOutOfBoundsException.class, EnvUtil::isJDK6OrHigher, "Splitting an empty version string may cause ArrayIndexOutOfBoundsException");
    }
}
