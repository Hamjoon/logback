package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemInfoTest {

    private static final String PROP_NAME = "java.vendor";
    private String originalValue;

    /**
     * Save the original system property so that the test suite does not
     * interfere with the environment in which it is executed.
     */
    @Before
    public void saveOriginalProperty() {
        originalValue = System.getProperty(PROP_NAME);
    }

    /**
     * Restore the original value after each test.
     */
    @After
    public void restoreOriginalProperty() {
        if (originalValue != null) {
            System.setProperty(PROP_NAME, originalValue);
        } else {
            System.clearProperty(PROP_NAME);
        }
    }

    /**
     * Basic sanity check – the JVM normally defines this property,
     * therefore the method should return a non‑null string.
     */
    @Test
    public void basicGetJavaVendorReturnsNonNull() {
        assertNotNull(SystemInfo.getJavaVendor());
    }

    /**
     * The method must reflect the current value of the system property.
     * We set a known value and verify that it is returned.
     */
    @Test
    public void getJavaVendorReturnsOverriddenValue() {
        System.setProperty(PROP_NAME, "TestVendor");
        assertEquals("TestVendor", SystemInfo.getJavaVendor());
    }

    /**
     * When the property is not present, the helper falls back to the
     * supplied default (null). The method therefore should return null.
     */
    @Test
    public void getJavaVendorReturnsNullWhenPropertyMissing() {
        System.clearProperty(PROP_NAME);
        assertNull(SystemInfo.getJavaVendor());
    }
}
