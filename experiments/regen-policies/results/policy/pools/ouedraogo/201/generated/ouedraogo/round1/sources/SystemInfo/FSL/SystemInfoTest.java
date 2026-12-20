package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SystemInfoTest {

    /**
     * Helper that temporarily sets a system property and restores its original
     * value after the test code has been executed.
     *
     * @param key   the system property key
     * @param value the value to set (may be {@code null} to clear the property)
     * @param runnable code that is executed while the property is set
     */
    private void withSystemProperty(String key, String value, Runnable runnable) {
        String original = System.getProperty(key);
        try {
            if (value == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, value);
            }
            runnable.run();
        } finally {
            if (original == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, original);
            }
        }
    }

    @Test
    public void testGetJavaVendorWhenPropertyIsSet() {
        final String expected = "Acme Java Vendor";
        withSystemProperty("java.vendor", expected, () -> {
            String actual = SystemInfo.getJavaVendor();
            assertEquals("The method should return the value of the 'java.vendor' system property",
                    expected, actual);
        });
    }

    @Test
    public void testGetJavaVendorWhenPropertyIsNotSet() {
        withSystemProperty("java.vendor", null, () -> {
            String actual = SystemInfo.getJavaVendor();
            assertNull("When 'java.vendor' is not defined the method should return null", actual);
        });
    }

    @Test
    public void testGetJavaVendorWhenPropertyIsEmptyString() {
        final String expected = "";
        withSystemProperty("java.vendor", expected, () -> {
            String actual = SystemInfo.getJavaVendor();
            assertEquals("The method should return an empty string if the property is set to empty",
                    expected, actual);
        });
    }

    @Test
    public void testGetJavaVendorIsIndependentFromOtherProperties() {
        // Change a different system property and ensure it does not affect the result
        final String otherKey = "java.version";
        final String otherValue = "1.8.0_test";
        final String vendorValue = "TestVendor";

        String originalOther = System.getProperty(otherKey);
        try {
            System.setProperty(otherKey, otherValue);
            withSystemProperty("java.vendor", vendorValue, () -> {
                String actual = SystemInfo.getJavaVendor();
                assertEquals("Only 'java.vendor' should influence the result", vendorValue, actual);
            });
        } finally {
            if (originalOther == null) {
                System.clearProperty(otherKey);
            } else {
                System.setProperty(otherKey, originalOther);
            }
        }
    }

    @Test
    public void testGetJavaVendorMultipleCallsReturnConsistentResult() {
        final String vendor = "ConsistentVendor";
        withSystemProperty("java.vendor", vendor, () -> {
            String firstCall = SystemInfo.getJavaVendor();
            String secondCall = SystemInfo.getJavaVendor();
            assertEquals("Repeated calls should return the same value", firstCall, secondCall);
            assertEquals("Returned value must match the set property", vendor, firstCall);
        });
    }
}
