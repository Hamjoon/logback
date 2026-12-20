package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Assume;

import static org.junit.Assert.*;

import java.security.Permission;

/**
 * Tests for {@link OptionHelper#getSystemProperty(String)}.
 */
public class OptionHelper_getSystemProperty_10_SBTest {

    @Test
    public void testGetSystemProperty() {
        // Preserve the original security manager so we can restore it later.
        SecurityManager originalSecurityManager = System.getSecurityManager();

        try {
            // -----------------------------------------------------------------
            // Normal case – the property is readable and should be returned.
            // -----------------------------------------------------------------
            System.setProperty("optionhelper.test", "value123");
            assertEquals("value123", OptionHelper.getSystemProperty("optionhelper.test"));

            // -----------------------------------------------------------------
            // Restricted case – a SecurityManager blocks access to the property.
            // -----------------------------------------------------------------
            System.setProperty("optionhelper.restricted", "secret");

            // Some JVMs (e.g. recent JDKs) no longer allow installing a SecurityManager
            // and will throw UnsupportedOperationException. In that situation we simply
            // skip the restricted‑access part of the test.
            boolean canInstallSecurityManager = true;
            try {
                System.setSecurityManager(new SecurityManager() {
                    @Override
                    public void checkPermission(Permission perm) {
                        // Allow everything else.
                    }

                    @Override
                    public void checkPropertyAccess(String key) {
                        if ("optionhelper.restricted".equals(key)) {
                            throw new SecurityException("Access denied for key: " + key);
                        }
                    }
                });
            } catch (UnsupportedOperationException | SecurityException e) {
                // Installing a SecurityManager is not supported in this runtime.
                canInstallSecurityManager = false;
            }

            // If we cannot install a SecurityManager, skip the rest of this test.
            Assume.assumeTrue("SecurityManager not supported – skipping restricted property test",
                    canInstallSecurityManager);

            // The helper should catch the SecurityException and return null.
            assertNull(OptionHelper.getSystemProperty("optionhelper.restricted"));
        } finally {
            // Restore the original security manager and clean up the test properties.
            System.setSecurityManager(originalSecurityManager);
            System.clearProperty("optionhelper.test");
            System.clearProperty("optionhelper.restricted");
        }
    }
}
