package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.security.Permission;
import java.util.Properties;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OptionHelper_getSystemProperties_Test {

    /**
     * Holds the original SecurityManager so we can restore it after each test.
     */
    private static SecurityManager originalSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the current SecurityManager before each test.
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original SecurityManager to avoid side‑effects on other tests.
        System.setSecurityManager(originalSecurityManager);
    }

    @Test
    @DisplayName("getSystemProperties() returns the JVM system properties when no security restriction exists")
    void returnsSystemPropertiesWhenAllowed() {
        // Given: the current JVM system properties (no security restriction)
        Properties expected = System.getProperties();
        // When
        Properties actual = OptionHelper.getSystemProperties();
        // Then
        assertSame(expected, actual, "OptionHelper should return the exact same Properties instance from System.getProperties()");
        // Additionally verify that a well‑known property is present.
        assertNotNull(actual.getProperty("java.version"), "The returned Properties should contain standard keys such as \"java.version\"");
    }

    @Test
    @DisplayName("getSystemProperties() returns an empty Properties object when a SecurityException is thrown")
    void returnsEmptyPropertiesWhenSecurityException() {
        // Given: install a SecurityManager that denies property access.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPropertiesAccess() {
                throw new SecurityException("Access to system properties is denied for testing");
            }

            // Allow all other permissions so the test does not fail for unrelated checks.
            @Override
            public void checkPermission(Permission perm) {
                // No‑op
            }
        });
        // When
        Properties result = OptionHelper.getSystemProperties();
        // Then
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "When a SecurityException occurs, an empty Properties instance must be returned");
    }

    @Test
    @DisplayName("returns a distinct Properties instance and modifications do not affect real system properties")
    void returnsDistinctPropertiesAndIsIsolated() {
        // Capture the real system properties before we install the restrictive SecurityManager.
        Properties realSystemProps = System.getProperties();
        // Install a SecurityManager that throws SecurityException on property access.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPropertiesAccess() {
                throw new SecurityException("Denied for test");
            }

            @Override
            public void checkPermission(Permission perm) {
                // No‑op
            }
        });
        // When
        Properties isolated = OptionHelper.getSystemProperties();
        // Then
        assertNotNull(isolated, "Method must return a non‑null Properties object");
        assertNotSame(realSystemProps, isolated, "The returned Properties must be a newly created instance, not the real system properties");
        // Add a dummy entry to the isolated Properties.
        isolated.setProperty("test.key", "value");
        // Verify that the real system properties are untouched.
        assertNull(realSystemProps.getProperty("test.key"), "Modifying the isolated Properties must not affect System.getProperties()");
    }

    @Test
    @DisplayName("returns the original System.getProperties() instance after removing restrictive SecurityManager")
    void returnsSystemPropertiesAfterSecurityManagerRemoval() {
        // Step 1 – install a restrictive SecurityManager and verify the fallback behaviour.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPropertiesAccess() {
                throw new SecurityException("Temporarily blocked");
            }

            @Override
            public void checkPermission(Permission perm) {
                // No‑op
            }
        });
        Properties fallback = OptionHelper.getSystemProperties();
        assertTrue(fallback.isEmpty(), "Fallback should be empty while the SecurityManager blocks access");
        // Step 2 – remove the restrictive SecurityManager.
        System.setSecurityManager(null);
        // When
        Properties after = OptionHelper.getSystemProperties();
        // Then
        assertSame(System.getProperties(), after, "After clearing the SecurityManager, OptionHelper must return the original System.getProperties() instance");
    }
}
