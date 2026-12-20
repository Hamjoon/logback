package ch.qos.logback.core.util;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.security.Permission;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ContextAware;
import java.util.PropertyPermission;

@ExtendWith(MockitoExtension.class)
class OptionHelper_setSystemProperty_Test {

    /**
     * Original security manager – restored after each test.
     */
    private static SecurityManager originalSecurityManager;

    /**
     * Mock used to verify error handling.
     */
    @Mock
    ContextAware contextAware;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the current security manager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear any system property that might have been set during the test.
        System.clearProperty("test.key");
        System.clearProperty("optionhelper.test.key");
        System.clearProperty("security.test.key");
        System.clearProperty("null.key.test");
        System.clearProperty("null.value.test");
        System.clearProperty("empty.key.test");
        System.clearProperty("override.test.key");
        System.clearProperty("empty.value.test");
        System.clearProperty("sec.nullca.key");
        // Restore the original security manager (in case a test replaced it).
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the original security manager is reinstated for the whole JVM.
        System.setSecurityManager(originalSecurityManager);
    }

    @Test
    void setSystemProperty_successful() {
        // GIVEN
        String key = "test.key";
        String value = "testValue";
        // WHEN
        OptionHelper.setSystemProperty(contextAware, key, value);
        // THEN
        assertEquals(value, System.getProperty(key), "System property should have been set by the method");
        // No error should have been reported to the ContextAware mock.
        verifyNoInteractions(contextAware);
    }

    @Test
    void setSystemProperty_securityException_isReported() {
        // GIVEN
        String key = "test.key";
        String value = "testValue";
        // Install a restrictive SecurityManager that throws a SecurityException
        // whenever a write permission on a system property is checked.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything else, but block write access to the test key.
                if (perm instanceof PropertyPermission) {
                    PropertyPermission pp = (PropertyPermission) perm;
                    if ("write".equals(pp.getActions()) && key.equals(pp.getName())) {
                        throw new SecurityException("Denied by test security manager");
                    }
                }
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                // Delegate to the single‑argument version.
                checkPermission(perm);
            }

            @Override
            public void checkPropertyAccess(String key) {
                // Allow read access.
            }
        });
        // WHEN
        OptionHelper.setSystemProperty(contextAware, key, value);
        // THEN
        // The property must not be set because the security manager blocked it.
        assertNull(System.getProperty(key), "Property must not be set when a SecurityException occurs");
        // Verify that the ContextAware received an error with the expected message.
        verify(contextAware, times(1)).addError(contains("Failed to set system property [" + key + "]"), any(SecurityException.class));
    }

    /* --------------------------------------------------------------
     *  Null key handling
     * -------------------------------------------------------------- */
    @Test
    void setSystemProperty_nullKey_throwsNullPointerException() {
        // GIVEN
        String key = null;
        String value = "anyValue";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperty(contextAware, key, value), "Passing a null key should result in NullPointerException");
        verifyNoInteractions(contextAware);
    }

    /* --------------------------------------------------------------
     *  Null value handling
     * -------------------------------------------------------------- */
    @Test
    void setSystemProperty_nullValue_throwsNullPointerException() {
        // GIVEN
        String key = "null.value.test";
        String value = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperty(contextAware, key, value), "Passing a null value should result in NullPointerException");
        verifyNoInteractions(contextAware);
        assertNull(System.getProperty(key), "No property should be created when value is null");
    }

    /* --------------------------------------------------------------
     *  Empty key handling
     * -------------------------------------------------------------- */
    @Test
    void setSystemProperty_emptyKey_throwsIllegalArgumentException() {
        // GIVEN
        String key = "";
        String value = "emptyKeyValue";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> OptionHelper.setSystemProperty(contextAware, key, value), "An empty key should cause IllegalArgumentException");
        verifyNoInteractions(contextAware);
        // No need to query System.getProperty("") because that itself throws
        // IllegalArgumentException.  The absence of the property is already
        // guaranteed by the exception thrown above.
    }

    /* --------------------------------------------------------------
     *  Override existing property
     * -------------------------------------------------------------- */
    @Test
    void setSystemProperty_overwritesExistingProperty() {
        // GIVEN
        String key = "override.test.key";
        // pre‑existing value
        System.setProperty(key, "oldValue");
        String newValue = "newValue";
        // WHEN
        OptionHelper.setSystemProperty(contextAware, key, newValue);
        // THEN
        assertEquals(newValue, System.getProperty(key), "The existing system property should be overwritten with the new value");
        verifyNoInteractions(contextAware);
    }

    /* --------------------------------------------------------------
     *  Empty string value handling
     * -------------------------------------------------------------- */
    @Test
    void setSystemProperty_emptyStringValue_isStored() {
        // GIVEN
        String key = "empty.value.test";
        // empty but non‑null
        String value = "";
        // WHEN
        OptionHelper.setSystemProperty(contextAware, key, value);
        // THEN
        assertEquals(value, System.getProperty(key), "Empty string value should be stored as the property value");
        verifyNoInteractions(contextAware);
    }

    /* --------------------------------------------------------------
     *  Null ContextAware with SecurityException
     * -------------------------------------------------------------- */
    @Test
    void setSystemProperty_nullContextAware_securityException_leadsToNPE() {
        // GIVEN
        String key = "sec.nullca.key";
        String value = "someValue";
        // Restrictive SecurityManager that throws for the test key.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                if (perm instanceof PropertyPermission) {
                    PropertyPermission pp = (PropertyPermission) perm;
                    if ("write".equals(pp.getActions()) && key.equals(pp.getName())) {
                        throw new SecurityException("Denied by test security manager");
                    }
                }
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                checkPermission(perm);
            }
        });
        // WHEN / THEN
        // The method catches the SecurityException and then attempts to call
        // addError on a null ContextAware, which results in NullPointerException.
        assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperty(null, key, value), "A null ContextAware should cause NPE when the catch block tries to log the error");
        // The property must not be set because the SecurityException prevented it.
        assertNull(System.getProperty(key), "Property must remain unset after the failure");
    }
}
