package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Assume;
import org.junit.Test;
import org.mockito.Mockito;

import java.security.Permission;
import java.util.PropertyPermission;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OptionHelper_setSystemProperty_12_SBTest {

    @Test
    public void testSetSystemProperty() {
        // ---------- normal case ----------
        ContextAware normalAware = mock(ContextAware.class);
        String key = "optionHelper.test.key";
        String value = "someValue";

        // ensure the property is not set before the test
        System.clearProperty(key);
        assertNull(System.getProperty(key));

        // invoke the method under test
        OptionHelper.setSystemProperty(normalAware, key, value);

        // property should be set and no error should be reported
        assertEquals(value, System.getProperty(key));
        verify(normalAware, never()).addError(anyString(), any(Throwable.class));

        // clean up
        System.clearProperty(key);

        // ---------- security‑exception case ----------
        // Some JDK versions (e.g. JDK 17+) deprecate the SecurityManager and
        // may throw UnsupportedOperationException when trying to install one.
        // We therefore guard the test with an assumption that a SecurityManager
        // can be installed. If it cannot, the test is skipped rather than failed.
        ContextAware errorAware = mock(ContextAware.class);
        SecurityManager originalSm = System.getSecurityManager();

        boolean canInstallSecurityManager = true;
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(Permission perm) {
                    // allow everything else
                    if (perm instanceof PropertyPermission && "write".equals(perm.getActions())) {
                        throw new SecurityException("disallowed");
                    }
                }
            });
        } catch (UnsupportedOperationException | SecurityException e) {
            // The runtime does not allow installing a SecurityManager.
            canInstallSecurityManager = false;
        }

        // If we cannot install a SecurityManager, skip the remainder of this test.
        Assume.assumeTrue("SecurityManager not supported in this runtime", canInstallSecurityManager);

        try {
            // attempt to set the property – should trigger a SecurityException
            OptionHelper.setSystemProperty(errorAware, key, value);

            // verify that addError was called with the expected message and exception
            verify(errorAware, times(1)).addError(
                    eq("Failed to set system property [" + key + "]"),
                    any(SecurityException.class));

            // property must not have been set
            assertNull(System.getProperty(key));
        } finally {
            // restore original SecurityManager and clean up any leftover property
            System.setSecurityManager(originalSm);
            System.clearProperty(key);
        }
    }
}
