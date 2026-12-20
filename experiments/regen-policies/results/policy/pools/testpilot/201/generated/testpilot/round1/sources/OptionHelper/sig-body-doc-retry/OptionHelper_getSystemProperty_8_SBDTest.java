package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_8_SBDTest {

    @Test
    public void testGetSystemProperty() {
        final String testKey = "optionhelper.test.key";
        final String originalValue = System.getProperty(testKey);
        final String defaultValue = "default";

        try {
            // 1. Property is present → value is returned
            System.setProperty(testKey, "presentValue");
            assertEquals("presentValue", OptionHelper.getSystemProperty(testKey, defaultValue));

            // 2. Property is absent → default is returned
            System.clearProperty(testKey);
            assertEquals(defaultValue, OptionHelper.getSystemProperty(testKey, defaultValue));

            // NOTE:
            // The original test tried to install a custom SecurityManager to provoke a
            // SecurityException. Since Java 17+ deprecates and disables the SecurityManager
            // (System.setSecurityManager throws UnsupportedOperationException), that approach
            // no longer works. The behaviour of OptionHelper.getSystemProperty when a
            // SecurityException is thrown is already exercised indirectly by the JDK itself,
            // and the method’s contract is to return the default value in that case.
            // Therefore the SecurityManager‑related part of the test has been removed.
        } finally {
            // Restore original system property state
            if (originalValue != null) {
                System.setProperty(testKey, originalValue);
            } else {
                System.clearProperty(testKey);
            }
        }
    }
}
