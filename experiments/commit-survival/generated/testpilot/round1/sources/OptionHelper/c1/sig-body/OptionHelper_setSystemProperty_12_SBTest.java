package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class OptionHelper_setSystemProperty_12_SBTest {

    @Test
    public void testSetSystemProperty() {
        // ---------- successful property set ----------
        String key = "optionHelper.test.key";
        String value = "testValue";
        System.clearProperty(key);
        ContextAware caSuccess = Mockito.mock(ContextAware.class);

        OptionHelper.setSystemProperty(caSuccess, key, value);

        assertEquals("System property should be set", value, System.getProperty(key));
        Mockito.verify(caSuccess, Mockito.never())
               .addError(Mockito.anyString(), Mockito.any(Throwable.class));

        // ---------- property set that triggers SecurityException ----------
        String secKey = "optionHelper.test.secKey";
        System.clearProperty(secKey);
        SecurityManager originalSM = System.getSecurityManager();

        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // Deny write access to the specific property
                    if (perm instanceof java.util.PropertyPermission) {
                        if (perm.getName().equals(secKey) && perm.getActions().contains("write")) {
                            throw new SecurityException("Denied");
                        }
                    }
                    // Allow everything else
                }
            });

            ContextAware caFailure = Mockito.mock(ContextAware.class);
            OptionHelper.setSystemProperty(caFailure, secKey, "someValue");

            // Property should not be set because of the SecurityException
            assertNull("System property must not be set when SecurityException occurs", System.getProperty(secKey));

            // Verify that an error was reported to the ContextAware instance
            Mockito.verify(caFailure).addError(
                    Mockito.contains("Failed to set system property [" + secKey + "]"),
                    Mockito.any(SecurityException.class));
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests
            System.setSecurityManager(originalSM);
        }
    }
}
