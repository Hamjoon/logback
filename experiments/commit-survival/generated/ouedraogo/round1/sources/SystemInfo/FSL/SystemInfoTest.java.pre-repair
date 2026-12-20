package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// No mocking is required for this simple utility class.
// The tests manipulate the real JVM system properties and restore them afterwards.

public class SystemInfoTest {

    private static final String JAVA_VENDOR_KEY = "java.vendor";
    private String originalJavaVendor;

    @Before
    public void saveOriginalProperty() {
        // Preserve the original value (may be null)
        originalJavaVendor = System.getProperty(JAVA_VENDOR_KEY);
    }

    @After
    public void restoreOriginalProperty() {
        // Restore the original value exactly as it was before the test.
        if (originalJavaVendor != null) {
            System.setProperty(JAVA_VENDOR_KEY, originalJavaVendor);
        } else {
            System.clearProperty(JAVA_VENDOR_KEY);
        }
    }

    @Test
    public void testGetJavaVendorWhenPropertyIsDefined() {
        // Arrange
        String expectedVendor = "Acme Corp Java Vendor";
        System.setProperty(JAVA_VENDOR_KEY, expectedVendor);

        // Act
        String actualVendor = SystemInfo.getJavaVendor();

        // Assert
        assertEquals("The returned java vendor should match the system property value.", expectedVendor, actualVendor);
    }

    @Test
    public void testGetJavaVendorWhenPropertyIsUndefined() {
        // Arrange
        System.clearProperty(JAVA_VENDOR_KEY);

        // Act
        String actualVendor = SystemInfo.getJavaVendor();

        // Assert
        assertNull("When the system property is not set, getJavaVendor should return null.", actualVendor);
    }

    @Test
    public void testGetJavaVendorWhenPropertyIsEmptyString() {
        // Arrange
        System.setProperty(JAVA_VENDOR_KEY, "");

        // Act
        String actualVendor = SystemInfo.getJavaVendor();

        // Assert
        // An empty string is a legitimate value; the method should return it unchanged.
        assertThat("Empty string property should be returned as empty string.", actualVendor, Matchers.isEmptyString());
    }

    @Test
    public void testGetJavaVendorDoesNotModifySystemProperty() {
        // Arrange
        String originalValue = "Original Vendor";
        System.setProperty(JAVA_VENDOR_KEY, originalValue);

        // Act
        SystemInfo.getJavaVendor();

        // Assert
        // Ensure the system property remains unchanged after the call.
        String afterCallValue = System.getProperty(JAVA_VENDOR_KEY);
        assertEquals("System property must remain unchanged after getJavaVendor call.", originalValue, afterCallValue);
    }
}
