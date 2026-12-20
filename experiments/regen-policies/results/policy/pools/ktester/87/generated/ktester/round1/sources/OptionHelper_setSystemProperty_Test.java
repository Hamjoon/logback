package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.Permission;
import java.security.SecurityPermission;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OptionHelper_setSystemProperty_Test {

    /**
     * The mock that will receive error notifications when a SecurityException occurs.
     */
    @Mock
    ContextAware contextAware;

    /**
     * The key/value pair used in the tests.
     */
    private static final String TEST_KEY = "optionHelper.test.key";

    private static final String TEST_VALUE = "someValue";

    /**
     * Keep the original SecurityManager so we can restore it after the suite finishes.
     */
    private static SecurityManager originalSecurityManager;

    @BeforeAll
    static void setupBeforeAll() {
        // Save the current SecurityManager (may be null) so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the test key is not left over from a previous run.
        System.clearProperty(TEST_KEY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the property that may have been set by a successful test.
        System.clearProperty(TEST_KEY);
        // Reset any custom SecurityManager that might have been installed.
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original SecurityManager for the JVM (good citizenship).
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Verify that a normal call to {@code setSystemProperty} stores the property
     * and does **not** report an error to the {@link ContextAware} instance.
     */
    @Test
    void testSetSystemPropertySuccess() {
        // Act
        OptionHelper.setSystemProperty(contextAware, TEST_KEY, TEST_VALUE);
        // Assert
        assertEquals(TEST_VALUE, System.getProperty(TEST_KEY), "System property should be set to the supplied value");
        // No error should be reported to the mocked ContextAware.
        verifyNoInteractions(contextAware);
    }

    /**
     * Verify that when {@code System.setProperty} throws a {@link SecurityException},
     * the {@link ContextAware#addError(String, Throwable)} method is invoked with an
     * appropriate message that contains the offending key.
     */
    @Test
    void testSetSystemPropertySecurityException() {
        // Install a SecurityManager that forbids writing the test property.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything else.
                if (perm instanceof java.util.PropertyPermission) {
                    java.util.PropertyPermission pp = (java.util.PropertyPermission) perm;
                    if ("write".equals(pp.getActions()) && Objects.equals(pp.getName(), TEST_KEY)) {
                        throw new SecurityException("Denied write access to property " + TEST_KEY);
                    }
                }
                // For other permissions, delegate to the default implementation.
                // (The default implementation does nothing, which is fine for our test.)
            }

            // The JDK also calls this overload for some operations; delegate to the above.
            @Override
            public void checkPermission(Permission perm, Object context) {
                checkPermission(perm);
            }
        });
        // Act
        OptionHelper.setSystemProperty(contextAware, TEST_KEY, TEST_VALUE);
        // Assert
        // The property must not have been set because the SecurityManager blocked it.
        assertNull(System.getProperty(TEST_KEY), "Property should not be set when a SecurityException is thrown");
        // Verify that an error was reported with a message containing the key.
        verify(contextAware, times(1)).addError(contains("Failed to set system property [" + TEST_KEY + "]"), any(SecurityException.class));
    }

    /**
     * Passing a {@code null} key to {@code System.setProperty} results in a
     * {@link NullPointerException}.  {@code OptionHelper#setSystemProperty}
     * does not catch this, so the exception should propagate.
     */
    @Test
    void testSetSystemProperty_nullKey_throwsNPE() {
        assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperty(contextAware, null, TEST_VALUE), "A null key should cause NullPointerException to propagate");
    }

    /**
     * Passing a {@code null} value to {@code System.setProperty} results in a
     * {@link NullPointerException}.  The method should let it bubble up.
     */
    @Test
    void testSetSystemProperty_nullValue_throwsNPE() {
        assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperty(contextAware, TEST_KEY, null), "A null value should cause NullPointerException to propagate");
    }

    /**
     * An empty string key is illegal for {@code System.setProperty} and causes
     * {@link IllegalArgumentException}.  The helper method does not handle it.
     */
    @Test
    void testSetSystemProperty_emptyKey_throwsIAE() {
        assertThrows(IllegalArgumentException.class, () -> OptionHelper.setSystemProperty(contextAware, "", TEST_VALUE), "An empty key should cause IllegalArgumentException to propagate");
    }

    /**
     * When a {@link SecurityException} is thrown and {@code contextAware} is {@code null},
     * the catch block attempts to invoke {@code addError} on a null reference,
     * resulting in a {@link NullPointerException}.
     */
    @Test
    void testSetSystemProperty_nullContextAware_securityException_throwsNPE() {
        // Install a SecurityManager that denies writing the test property.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                if (perm instanceof java.util.PropertyPermission) {
                    java.util.PropertyPermission pp = (java.util.PropertyPermission) perm;
                    if ("write".equals(pp.getActions()) && Objects.equals(pp.getName(), TEST_KEY)) {
                        throw new SecurityException("Denied write access to property " + TEST_KEY);
                    }
                }
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                checkPermission(perm);
            }
        });
        // Act & Assert: we expect a NullPointerException because the catch block
        // tries to call addError on a null ContextAware.
        assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperty(null, TEST_KEY, TEST_VALUE), "When contextAware is null and a SecurityException occurs, a NullPointerException should be thrown");
    }
}
