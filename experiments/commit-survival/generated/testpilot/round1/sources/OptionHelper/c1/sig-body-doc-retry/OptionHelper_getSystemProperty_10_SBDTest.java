package ch.qos.logback.core.util;

import org.junit.Assume;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_10_SBDTest {

    @Test
    public void testGetSystemProperty() {
        // ----- Normal case: property is readable -----
        String normalKey = "optionHelper.test.key";
        String normalValue = "testValue";
        System.setProperty(normalKey, normalValue);
        try {
            assertEquals("Should return the system property value when accessible",
                    normalValue, OptionHelper.getSystemProperty(normalKey));
        } finally {
            System.clearProperty(normalKey);
        }

        // ----- SecurityException case: property access is denied -----
        // Some JVMs (e.g., recent JDKs) no longer allow installing a SecurityManager
        // and will throw UnsupportedOperationException. In that situation we simply
        // skip this part of the test.
        String secureKey = "optionHelper.secure.key";
        System.setProperty(secureKey, "shouldNotBeReturned");
        SecurityManager originalSm = System.getSecurityManager();

        SecurityManager testSm = new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String prop) {
                if (secureKey.equals(prop)) {
                    throw new SecurityException("Access denied for key: " + prop);
                }
            }
        };

        try {
            // Try to install the test SecurityManager; if the JVM refuses, skip the test.
            try {
                System.setSecurityManager(testSm);
            } catch (UnsupportedOperationException e) {
                // SecurityManager installation not supported – skip the security‑exception scenario.
                Assume.assumeTrue("SecurityManager not supported in this JVM; skipping security test.", false);
                return; // unreachable, but keeps the compiler happy
            }

            // Now the call should catch the SecurityException and return null.
            assertNull("Should return null when a SecurityException is thrown",
                    OptionHelper.getSystemProperty(secureKey));
        } finally {
            // Restore the original SecurityManager and clean up the test property.
            System.setSecurityManager(originalSm);
            System.clearProperty(secureKey);
        }
    }
}
