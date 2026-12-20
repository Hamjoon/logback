package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.security.Permission;
import java.util.PropertyPermission;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK5_Test {

    /**
     * Holds the original {@code java.version} system property value.
     */
    private String originalJavaVersion;

    @BeforeEach
    void setupBeforeEach() {
        // Save the current system property so we can restore it after the test.
        originalJavaVersion = System.getProperty("java.version");
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original property (or clear it if it was null).
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
    }

    @Test
    void whenJavaVersionIsLessThan5_thenIsJDK5ReturnsFalse() {
        System.setProperty("java.version", "1.4.xx");
        assertFalse(EnvUtil.isJDK5(), "Java version 1.4.xx should not be considered JDK 5 or higher");
    }

    @Test
    void whenJavaVersionEquals5_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "1.5");
        assertTrue(EnvUtil.isJDK5(), "Java version 1.5 should be considered JDK 5");
    }

    @Test
    void whenJavaVersionIs5WithSuffix_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "1.5.xx");
        assertTrue(EnvUtil.isJDK5(), "Java version 1.5.xx should be considered JDK 5");
    }

    @Test
    void whenJavaVersionIs6_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "1.6.xx");
        assertTrue(EnvUtil.isJDK5(), "Java version 1.6.xx should be considered at least JDK 5");
    }

    @Test
    void whenJavaVersionIs7_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "1.7.xx");
        assertTrue(EnvUtil.isJDK5(), "Java version 1.7.xx should be considered at least JDK 5");
    }

    @Test
    void whenJavaVersionIs8_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "1.8.xx");
        assertTrue(EnvUtil.isJDK5(), "Java version 1.8.xx should be considered at least JDK 5");
    }

    @Test
    void whenJavaVersionIs9_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "9");
        assertTrue(EnvUtil.isJDK5(), "Java version 9 should be considered at least JDK 5");
    }

    @Test
    void whenJavaVersionIsFutureRelease_thenIsJDK5ReturnsTrue() {
        System.setProperty("java.version", "21.0.1");
        assertTrue(EnvUtil.isJDK5(), "Future Java version 21.0.1 should still be considered at least JDK 5");
    }

    @ParameterizedTest(name = "[{index}] java.version=''{0}'' → expected={1}")
    @CsvSource({ // ----- Expected true (>= JDK 5) ---------------------------------
    "'1.5',               true", "'1.5.0_22',          true", "'5',                 true", "'05',                true", "'1.5.0_22-ea',       true", "'1.5.0_22-20200101.123456-1', true", // leading/trailing whitespace
    "' 1.5.0_22 ',        true", // trailing newline
    "'1.5.0_22\\n',       true", // trailing tab
    "'1.5.0_22\\t',       true", "'1.6.0',             true", "'1.7.0',             true", "'1.8.0_292',         true", "'9',                 true", "'21.0.1',            true", // ----- Expected false ( < JDK 5 or malformed) -------------------
    "'1.4.2',             false", "'4',                 false", "'',                  false", "'invalid-version',  false", "'1..5',              false", // will be handled specially below
    "'null',              false" })
    void parameterizedIsJDK5(String versionString, boolean expected) {
        // The special literal "null" is used in the CSV to indicate the property should be cleared.
        if ("null".equals(versionString)) {
            System.clearProperty("java.version");
        } else {
            System.setProperty("java.version", versionString);
        }
        assertEquals(expected, EnvUtil.isJDK5(), () -> "Unexpected result for java.version='" + versionString + "'");
    }

    @Test
    void whenSecurityManagerDeniesAccess_thenSecurityExceptionPropagates() {
        // Preserve any existing SecurityManager so we can restore it later.
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(Permission perm) {
                    // Allow everything except reading the "java.version" property.
                    if (perm instanceof PropertyPermission && "java.version".equals(perm.getName()) && "read".equals(perm.getActions())) {
                        throw new SecurityException("Access to java.version denied by test SecurityManager");
                    }
                }
            });
            // Ensure the property is not cached inside EnvUtil.
            System.clearProperty("java.version");
            // The call should now throw a SecurityException.
            assertThrows(SecurityException.class, EnvUtil::isJDK5, "Expected SecurityException when SecurityManager blocks access to java.version");
        } finally {
            // Restore the original SecurityManager to avoid affecting other tests.
            System.setSecurityManager(originalSm);
        }
    }

    @Test
    void whenJavaVersionPropertyIsMissing_thenIsJDK5ReturnsFalse() {
        System.clearProperty("java.version");
        assertFalse(EnvUtil.isJDK5(), "Missing java.version property should result in false");
    }
}
