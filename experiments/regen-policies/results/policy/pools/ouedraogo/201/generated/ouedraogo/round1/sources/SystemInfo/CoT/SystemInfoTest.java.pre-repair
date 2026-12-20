package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SystemInfoTest {

    // ------------------------------------------------------------------------
    // 1. List of public methods in SystemInfo
    // ------------------------------------------------------------------------
    // public static String getJavaVendor()
    // ------------------------------------------------------------------------

    private static final String PROPERTY_KEY = "java.vendor";
    private String originalValue;
    private boolean originalPresence;

    @Before
    public void saveOriginalProperty() {
        // Preserve the original state of the system property so that tests do not
        // interfere with the JVM or other tests.
        originalValue = System.getProperty(PROPERTY_KEY);
        originalPresence = System.getProperties().containsKey(PROPERTY_KEY);
    }

    @After
    public void restoreOriginalProperty() {
        // Restore the original state after each test.
        if (originalPresence) {
            System.setProperty(PROPERTY_KEY, originalValue);
        } else {
            System.clearProperty(PROPERTY_KEY);
        }
    }

    // ------------------------------------------------------------------------
    // 2. Basic functional test
    // ------------------------------------------------------------------------
    @Test
    public void testGetJavaVendor_ReturnsSystemProperty_WhenPropertyIsSet() {
        // Arrange
        String expected = "TestVendor";
        System.setProperty(PROPERTY_KEY, expected);

        // Act
        String actual = SystemInfo.getJavaVendor();

        // Assert
        assertEquals("The returned value must match the system property value", expected, actual);
    }

    // ------------------------------------------------------------------------
    // 3. Edge‑case tests
    // ------------------------------------------------------------------------

    @Test
    public void testGetJavaVendor_ReturnsNull_WhenPropertyIsNotSet() {
        // Arrange
        System.clearProperty(PROPERTY_KEY);
        // Act
        String actual = SystemInfo.getJavaVendor();
        // Assert
        assertNull("When the property is not defined, the method should return null", actual);
    }

    @Test
    public void testGetJavaVendor_ReturnsEmptyString_WhenPropertyIsEmpty() {
        // Arrange
        System.setProperty(PROPERTY_KEY, "");
        // Act
        String actual = SystemInfo.getJavaVendor();
        // Assert
        assertEquals("When the property is set to an empty string, the method should return the empty string", "", actual);
    }

    @Test
    public void testGetJavaVendor_ReturnsUnicodeString_WhenPropertyContainsUnicode() {
        // Arrange
        String unicodeVendor = "供应商-测试";
        System.setProperty(PROPERTY_KEY, unicodeVendor);
        // Act
        String actual = SystemInfo.getJavaVendor();
        // Assert
        assertEquals("Unicode characters must be returned unchanged", unicodeVendor, actual);
    }

    // ------------------------------------------------------------------------
    // 4. Exception handling – SecurityManager blocks access
    // ------------------------------------------------------------------------
    @Test(expected = SecurityException.class)
    public void testGetJavaVendor_ThrowsSecurityException_WhenAccessIsForbidden() {
        // Arrange: install a SecurityManager that denies access to the specific property.
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertyAccess(String key) {
                    if (PROPERTY_KEY.equals(key)) {
                        throw new SecurityException("Access to property " + key + " is denied");
                    }
                    // allow everything else
                }
            });

            // Act
            SystemInfo.getJavaVendor(); // should propagate the SecurityException
        } finally {
            // Restore the original SecurityManager to avoid side effects on other tests/JVM.
            System.setSecurityManager(originalSm);
        }
    }

    // ------------------------------------------------------------------------
    // 5. Consistency test – multiple calls return the same result without side effects
    // ------------------------------------------------------------------------
    @Test
    public void testGetJavaVendor_MultipleCallsReturnConsistentResult() {
        // Arrange
        String expected = "ConsistentVendor";
        System.setProperty(PROPERTY_KEY, expected);

        // Act & Assert
        for (int i = 0; i < 5; i++) {
            String actual = SystemInfo.getJavaVendor();
            assertEquals("Call #" + (i + 1) + " must return the same value", expected, actual);
        }
    }
}
