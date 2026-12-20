package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.Permission;
import java.util.Properties;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OptionHelper_getSystemProperties_Test {

    /**
     * Holds the original security manager so we can restore it after the tests.
     */
    private static SecurityManager originalSecurityManager;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the current security manager (may be null) for later restoration.
        originalSecurityManager = System.getSecurityManager();
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure each test starts with the original security manager (or none).
        System.setSecurityManager(originalSecurityManager);
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any custom security manager that a test may have installed.
        System.setSecurityManager(originalSecurityManager);
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager to avoid side‑effects on other tests.
        System.setSecurityManager(originalSecurityManager);
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Verify that, under normal circumstances, {@code OptionHelper.getSystemProperties()}
     * returns the same {@link Properties} object that {@link System#getProperties()}
     * provides.
     */
    @Test
    void testGetSystemPropertiesReturnsSystemProperties() {
        // Arrange – nothing special; the default security manager (or none) is active.
        Properties systemProps = System.getProperties();
        // Act
        Properties result = OptionHelper.getSystemProperties();
        // Assert – the same instance is returned.
        assertSame(systemProps, result, "OptionHelper.getSystemProperties() must return the System properties instance when access is allowed");
    }

    /**
     * Verify that when a {@link SecurityException} is thrown while accessing
     * system properties, {@code OptionHelper.getSystemProperties()} returns an
     * empty {@link Properties} object instead of propagating the exception.
     */
    @Test
    void testGetSystemPropertiesHandlesSecurityException() {
        // Arrange – install a security manager that denies property access.
        SecurityManager denyingManager = new SecurityManager() {

            @Override
            public void checkPropertiesAccess() {
                throw new SecurityException("Access to system properties is denied");
            }

            // Allow all other permission checks so the test does not fail for unrelated reasons.
            @Override
            public void checkPermission(Permission perm) {
                // no‑op
            }
        };
        System.setSecurityManager(denyingManager);
        // Act
        Properties result = OptionHelper.getSystemProperties();
        // Assert – method returns a non‑null, empty Properties instance.
        assertNotNull(result, "Result must never be null even when a SecurityException occurs");
        assertTrue(result.isEmpty(), "Resulting Properties should be empty when System.getProperties() throws SecurityException");
    }
}
