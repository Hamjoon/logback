package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SystemInfoTest {

    /**
     * Verifies that {@link SystemInfo#getJavaVendor()} returns the value of the
     * {@code java.vendor} system property when it is defined.
     */
    @Test
    public void testGetJavaVendorWhenPropertyIsSet() {
        final String original = System.getProperty("java.vendor");
        final String testValue = "TestVendor-123";

        try {
            // set a known value for the property
            System.setProperty("java.vendor", testValue);

            // invoke the method under test
            String result = SystemInfo.getJavaVendor();

            // the result should be exactly the value we set
            assertEquals("The java vendor should match the system property value", testValue, result);
        } finally {
            // restore the original property (or clear it if it was not set)
            if (original != null) {
                System.setProperty("java.vendor", original);
            } else {
                System.clearProperty("java.vendor");
            }
        }
    }

    /**
     * Verifies that {@link SystemInfo#getJavaVendor()} returns {@code null}
     * when the {@code java.vendor} system property is not defined.
     */
    @Test
    public void testGetJavaVendorWhenPropertyIsMissing() {
        final String original = System.getProperty("java.vendor");

        try {
            // Ensure the property is absent
            System.clearProperty("java.vendor");

            // invoke the method under test
            String result = SystemInfo.getJavaVendor();

            // The method should return null because the default supplied to
            // OptionHelper.getSystemProperty is null.
            assertNull("When java.vendor is not defined, getJavaVendor() should return null", result);
        } finally {
            // Restore the original state
            if (original != null) {
                System.setProperty("java.vendor", original);
            } else {
                System.clearProperty("java.vendor");
            }
        }
    }

    /**
     * Verifies that an empty {@code java.vendor} property is returned as an empty
     * string rather than {@code null}. This checks that the method does not
     * perform any additional transformation on the value.
     */
    @Test
    public void testGetJavaVendorWhenPropertyIsEmpty() {
        final String original = System.getProperty("java.vendor");

        try {
            System.setProperty("java.vendor", "");

            String result = SystemInfo.getJavaVendor();

            assertEquals("An empty java.vendor property should be returned as an empty string", "", result);
        } finally {
            // Restore original value
            if (original != null) {
                System.setProperty("java.vendor", original);
            } else {
                System.clearProperty("java.vendor");
            }
        }
    }
}
