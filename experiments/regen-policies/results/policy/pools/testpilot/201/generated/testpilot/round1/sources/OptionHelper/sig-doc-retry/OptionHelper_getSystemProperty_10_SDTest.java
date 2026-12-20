package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Assume;
import org.junit.Test;

import java.security.Permission;

import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_10_SDTest {

    @Test
    public void testGetSystemProperty() {
        final String key = "optionHelper.test.key";
        final String value = "testValue";

        // set a known system property
        System.setProperty(key, value);
        try {
            // normal case – property should be returned
            String normalResult = OptionHelper.getSystemProperty(key);
            assertEquals("Property should be retrieved when accessible", value, normalResult);

            // -----------------------------------------------------------------
            // The following block tests the behaviour when a SecurityException
            // is thrown while accessing a system property.  In recent JDKs
            // (starting with JDK 17) the SecurityManager API is deprecated and
            // calling System.setSecurityManager(...) throws an
            // UnsupportedOperationException.  To keep the test compatible with
            // both old and new JDKs we attempt to install a custom
            // SecurityManager and, if that fails, we simply skip the blocked‑
            // access part of the test.
            // -----------------------------------------------------------------
            SecurityManager originalSm = System.getSecurityManager();

            // try to install a custom SecurityManager; if the operation is not
            // supported we skip the rest of the test.
            try {
                SecurityManager blockingSm = new SecurityManager() {
                    @Override
                    public void checkPermission(Permission perm) {
                        // allow everything else
                    }

                    @Override
                    public void checkPropertyAccess(String k) {
                        if (key.equals(k)) {
                            throw new SecurityException("Access to property '" + k + "' is denied");
                        }
                    }
                };
                System.setSecurityManager(blockingSm);
            } catch (UnsupportedOperationException e) {
                // SecurityManager not supported on this runtime – skip the
                // remainder of the test that depends on it.
                Assume.assumeTrue("SecurityManager not supported; skipping blocked‑access test", false);
                return; // unreachable, but keeps the compiler happy
            }

            try {
                // when a SecurityException is thrown, OptionHelper should return null
                String blockedResult = OptionHelper.getSystemProperty(key);
                assertNull("When a SecurityException occurs, the method should return null", blockedResult);
            } finally {
                // restore the original SecurityManager (or null)
                System.setSecurityManager(originalSm);
            }
        } finally {
            // clean up the system property
            System.clearProperty(key);
        }
    }
}
