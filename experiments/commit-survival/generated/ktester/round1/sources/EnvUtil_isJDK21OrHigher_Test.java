package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EnvUtil_isJDK21OrHigher_Test {

    private String savedVersion;

    /**
     * Original security manager – restored after each test that changes it.
     */
    private SecurityManager savedSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original values so we can restore them after each test.
        savedVersion = System.getProperty("java.version");
        savedSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original java.version property
        if (savedVersion == null) {
            System.clearProperty("java.version");
        } else {
            System.setProperty("java.version", savedVersion);
        }
        // Restore the original security manager (if we replaced it)
        System.setSecurityManager(savedSecurityManager);
    }

    @Test
    void shouldReturnFalseWhenJdkVersionIsBelow21() {
        System.setProperty("java.version", "20.0.2");
        assertFalse(EnvUtil.isJDK21OrHigher(), "Expected false for JDK version 20.x");
    }

    @Test
    void shouldReturnTrueWhenJdkVersionIsExactly21() {
        System.setProperty("java.version", "21.0.1");
        assertTrue(EnvUtil.isJDK21OrHigher(), "Expected true for JDK version 21.0.1");
    }

    @Test
    void shouldReturnTrueWhenJdkVersionIsHigherThan21() {
        System.setProperty("java.version", "22");
        assertTrue(EnvUtil.isJDK21OrHigher(), "Expected true for JDK version 22");
    }

    @Test
    void shouldReturnTrueForNonStandard21VersionString() {
        // Some JDK builds include a build identifier after a '+' sign.
        System.setProperty("java.version", "21.0.0+10");
        assertTrue(EnvUtil.isJDK21OrHigher(), "Expected true for non‑standard version string '21.0.0+10'");
    }

    @Test
    void shouldReturnFalseWhenVersionStringIsUnparseable() {
        // An unparsable version should be treated as version 0, thus < 21.
        System.setProperty("java.version", "foobar");
        assertFalse(EnvUtil.isJDK21OrHigher(), "Expected false for an unparsable version string");
    }

    /* --------------------------------------------------------------
     *  Normal detection scenarios – parameterised for brevity
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] java.version=''{0}'' → expected={1}")
    @CsvSource({ // true cases (>=21)
    // leading/trailing whitespace
    "'21',                 true", // leading/trailing whitespace
    "'21.0.1',             true", // leading/trailing whitespace
    "'21.0.0+10',          true", // build metadata
    "' 21 ',               true", // early‑access identifier
    "'21.0.0+36-20240220.124500', true", // extra dot segment
    "'21-ea',              true", // non‑numeric suffix
    "'21.0.0.0',           true", // newline character
    "'21.0.0_invalid',     true", // tab character
    "'21\\n',              true", // future version
    "'21\\t',              true", // another future version
    "'22',                 true", // false cases (<21 or unparsable)
    "'23.0.2',             true", // empty string
    "'20',                 false", // empty string
    "'20.0.2',             false", // empty string
    "'11.0.22',            false", // empty string
    "'20.9.0',             false", // empty string
    "'0',                  false", // malformed string
    "'',                   false", // non‑numeric garbage
    "'invalid-version',   false", // negative number (treated as <21)
    "'foobar',            false", "'-1',                 false" })
    void shouldDetectJDK21OrHigherCorrectly(String versionString, boolean expected) {
        // Set the system property to the test value (including any escape sequences)
        System.setProperty("java.version", versionString);
        if (expected) {
            assertTrue(EnvUtil.isJDK21OrHigher(), () -> "Expected true for java.version='" + versionString + "'");
        } else {
            assertFalse(EnvUtil.isJDK21OrHigher(), () -> "Expected false for java.version='" + versionString + "'");
        }
    }

    /* --------------------------------------------------------------
     *  Edge case: java.version property is missing (null)
     * -------------------------------------------------------------- */
    @Test
    void shouldReturnFalseWhenJavaVersionPropertyIsMissing() {
        System.clearProperty("java.version");
        assertFalse(EnvUtil.isJDK21OrHigher(), "When java.version is not defined the method should return false");
    }

    /* --------------------------------------------------------------
     *  Exception handling tests
     * -------------------------------------------------------------- */
    @Test
    void shouldPropagateSecurityExceptionWhenPropertyAccessIsDenied() {
        // Install a SecurityManager that forbids reading "java.version"
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPropertyAccess(String key) {
                if ("java.version".equals(key)) {
                    throw new SecurityException("Access denied to java.version");
                }
                // allow all other property accesses
            }
        });
        // The call should throw the SecurityException we defined above
        SecurityException thrown = assertThrows(SecurityException.class, EnvUtil::isJDK21OrHigher, "Expected a SecurityException when the security manager blocks property access");
        assertEquals("Access denied to java.version", thrown.getMessage());
    }

    @Test
    void shouldThrowNumberFormatExceptionForNonNumericVersion() {
        // The implementation is expected to call Integer.parseInt on the major part.
        // Supplying "21a" should cause NumberFormatException to bubble up.
        System.setProperty("java.version", "21a");
        assertThrows(NumberFormatException.class, EnvUtil::isJDK21OrHigher, "Parsing '21a' should result in NumberFormatException");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForEmptyVersionString() {
        // Some implementations treat an empty string as an illegal argument.
        System.setProperty("java.version", "");
        assertThrows(IllegalArgumentException.class, EnvUtil::isJDK21OrHigher, "Empty version string should cause IllegalArgumentException");
    }
}
