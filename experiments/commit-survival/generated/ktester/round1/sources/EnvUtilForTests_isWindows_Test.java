package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.security.AccessControlException;

class EnvUtilForTests_isWindows_Test {

    private static String originalOsName;

    private static SecurityManager originalSecurityManager;

    /**
     * Helper SecurityManager that throws a configurable exception when
     * {@code System.getProperty("os.name")} is accessed.
     */
    private static final class BlockingSecurityManager extends SecurityManager {

        private final Class<? extends RuntimeException> exceptionToThrow;

        BlockingSecurityManager(Class<? extends RuntimeException> exceptionToThrow) {
            this.exceptionToThrow = exceptionToThrow;
        }

        @Override
        public void checkPermission(java.security.Permission perm) {
            // Allow everything else.
        }

        @Override
        public void checkPropertyAccess(String key) {
            if ("os.name".equals(key)) {
                try {
                    // Instantiate the exception (must have a no‑arg constructor).
                    throw exceptionToThrow.getDeclaredConstructor().newInstance();
                } catch (ReflectiveOperationException e) {
                    // Fallback – shouldn't happen for the used exception types.
                    throw new SecurityException("Unable to instantiate exception", e);
                }
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original OS name and security manager so we can restore them later.
        originalOsName = System.getProperty("os.name");
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original OS name.
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
        // Restore the original SecurityManager (if any).
        System.setSecurityManager(originalSecurityManager);
    }

    @Test
    void whenOsNameContainsWindows_thenIsWindowsReturnsTrue() {
        // given
        System.setProperty("os.name", "Windows 10");
        // when
        boolean result = EnvUtilForTests.isWindows();
        // then
        assertTrue(result, "Expected isWindows() to return true for OS name containing 'Windows'");
    }

    @Test
    void whenOsNameDoesNotContainWindows_thenIsWindowsReturnsFalse() {
        // given
        System.setProperty("os.name", "Linux");
        // when
        boolean result = EnvUtilForTests.isWindows();
        // then
        assertFalse(result, "Expected isWindows() to return false for OS name not containing 'Windows'");
    }

    @Test
    void whenOsNameContainsWindowsInDifferentCase_thenIsWindowsReturnsFalse() {
        // given
        // lower‑case 'w'
        System.setProperty("os.name", "windows 10");
        // when
        boolean result = EnvUtilForTests.isWindows();
        // then
        assertFalse(result, "Expected isWindows() to be case‑sensitive and return false for lower‑case 'windows'");
    }

    @Test
    void whenOsNamePropertyIsMissing_thenIsWindowsThrowsNullPointerException() {
        // given
        System.clearProperty("os.name");
        // when / then
        assertThrows(NullPointerException.class, EnvUtilForTests::isWindows, "Expected isWindows() to throw NPE when 'os.name' system property is not set");
    }

    @ParameterizedTest(name = "[{index}] os.name=''{0}'' → true")
    @ValueSource(strings = { // Windows word anywhere
    "Microsoft Windows Server 2019", // leading space
    " Windows 10", // trailing space
    "Windows 10 ", // no separating space
    "Windows10", // as part of longer token
    "MyWindowsOS", // Windows followed by a non‑breaking space
    "Windows\u00A0Server" })
    void whenOsNameContainsWindowsInVariousForms_thenIsWindowsReturnsTrue(String osName) {
        // given
        System.setProperty("os.name", osName);
        // when
        boolean result = EnvUtilForTests.isWindows();
        // then
        assertTrue(result, () -> "Expected isWindows() to return true for os.name='" + osName + "'");
    }

    @ParameterizedTest(name = "[{index}] os.name=''{0}'' → false")
    @ValueSource(strings = { // no Windows word
    "Linux", // lower‑case
    "windows 10", // upper‑case (case‑sensitive)
    "WINDOWS 10", // empty string
    "" })
    void whenOsNameDoesNotMatchExactly_thenIsWindowsReturnsFalse(String osName) {
        // given
        System.setProperty("os.name", osName);
        // when
        boolean result = EnvUtilForTests.isWindows();
        // then
        assertFalse(result, () -> "Expected isWindows() to return false for os.name='" + osName + "'");
    }

    @Test
    void whenSecurityManagerDeniesOsNameAccess_withSecurityException() {
        // given: a SecurityManager that throws SecurityException on property access
        System.setSecurityManager(new BlockingSecurityManager(SecurityException.class));
        // when / then: the same exception must propagate out of isWindows()
        assertThrows(SecurityException.class, EnvUtilForTests::isWindows, "Expected isWindows() to propagate SecurityException from SecurityManager");
    }

    @Test
    void whenSecurityManagerDeniesOsNameAccess_withAccessControlException() {
        // given: a SecurityManager that throws AccessControlException on property access
        System.setSecurityManager(new BlockingSecurityManager(AccessControlException.class));
        // when / then: the same exception must propagate out of isWindows()
        assertThrows(AccessControlException.class, EnvUtilForTests::isWindows, "Expected isWindows() to propagate AccessControlException from SecurityManager");
    }
}
