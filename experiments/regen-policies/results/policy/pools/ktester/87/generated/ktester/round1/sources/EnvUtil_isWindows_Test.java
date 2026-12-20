package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isWindows_Test {

    /**
     * Holds the original value of the "os.name" system property so we can restore it after each test.
     */
    private static String originalOsName;

    /**
     * Holds the original SecurityManager (may be {@code null}) so we can restore it after each test that installs a custom one.
     */
    private SecurityManager originalSecurityManager;

    @BeforeAll
    static void setupBeforeAll() {
        // Capture the original OS name once for the whole test suite.
        originalOsName = System.getProperty("os.name");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Save the current SecurityManager before each test that might replace it.
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original value (or clear the property if it was not set originally).
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
        // Restore the original SecurityManager (if we replaced it).
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the original value is definitely restored after the whole suite runs.
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
    }

    @Test
    @DisplayName("isWindows() should return true when os.name starts with \"Windows\"")
    void shouldReturnTrueForWindowsOs() {
        // given
        System.setProperty("os.name", "Windows 10");
        // when
        boolean result = EnvUtil.isWindows();
        // then
        assertTrue(result, "Expected isWindows() to return true for \"Windows 10\"");
    }

    @Test
    @DisplayName("isWindows() should return false for non‑Windows operating systems")
    void shouldReturnFalseForNonWindowsOs() {
        // given
        System.setProperty("os.name", "Linux");
        // when
        boolean result = EnvUtil.isWindows();
        // then
        assertFalse(result, "Expected isWindows() to return false for \"Linux\"");
    }

    @Test
    @DisplayName("isWindows() should return false when os.name is an empty string")
    void shouldReturnFalseForEmptyOsName() {
        // given
        System.setProperty("os.name", "");
        // when
        boolean result = EnvUtil.isWindows();
        // then
        assertFalse(result, "Expected isWindows() to return false for empty os.name");
    }

    @Test
    @DisplayName("isWindows() propagates SecurityException when a SecurityManager denies access to \"os.name\"")
    void shouldPropagateSecurityExceptionWhenAccessDenied() {
        // given: install a SecurityManager that throws SecurityException on property access
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPropertyAccess(String key) {
                if ("os.name".equals(key)) {
                    throw new SecurityException("Access to os.name is denied by test SecurityManager");
                }
                // delegate to the default implementation for other properties
                super.checkPropertyAccess(key);
            }
        });
        // when / then: the call should throw SecurityException
        SecurityException thrown = assertThrows(SecurityException.class, EnvUtil::isWindows, "Expected isWindows() to propagate SecurityException when os.name cannot be read");
        assertEquals("Access to os.name is denied by test SecurityManager", thrown.getMessage());
    }

    @Test
    @DisplayName("isWindows() throws NullPointerException when os.name property is not defined")
    void shouldThrowNPEWhenOsNameIsMissing() {
        // given: clear the property so System.getProperty returns null
        System.clearProperty("os.name");
        // when / then: NullPointerException is expected because the implementation does not guard against null
        NullPointerException thrown = assertThrows(NullPointerException.class, EnvUtil::isWindows, "Expected isWindows() to throw NullPointerException when os.name is null");
        // Optional: verify that the exception message mentions 'null' (implementation‑specific)
        // The JDK's default NPE message for a method call on null is typically null, so we do not assert on it.
    }
}
