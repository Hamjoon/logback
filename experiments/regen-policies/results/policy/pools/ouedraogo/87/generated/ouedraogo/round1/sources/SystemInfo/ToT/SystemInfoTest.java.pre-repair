package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SystemInfo#getJavaVendor()}.
 *
 * The method under test delegates to {@code OptionHelper.getSystemProperty("java.vendor", null)}.
 * Therefore the tests manipulate the underlying system property directly and verify that
 * the method returns the expected value in the following scenarios:
 *
 * 1. The property is defined with a non‑empty value.
 * 2. The property is defined with an empty string.
 * 3. The property is not defined (i.e., removed).
 *
 * Each test saves the original value of {@code java.vendor} (if any) and restores it
 * in {@link #tearDown()} to avoid side effects on other tests or the JVM.
 */
public class SystemInfoTest {

    /** The name of the system property accessed by {@link SystemInfo#getJavaVendor()}. */
    private static final String PROP_NAME = "java.vendor";

    /** Holds the original value of the property before any test mutates it. */
    private String originalValue;

    /** Flag indicating whether the property was originally present. */
    private boolean originallyPresent;

    @Before
    public void setUp() {
        // Remember the original state of the property.
        originalValue = System.getProperty(PROP_NAME);
        originallyPresent = (originalValue != null);
    }

    @After
    public void tearDown() {
        // Restore the original state to keep the JVM clean for subsequent tests.
        if (originallyPresent) {
            System.setProperty(PROP_NAME, originalValue);
        } else {
            System.clearProperty(PROP_NAME);
        }
    }

    /**
     * Verify that {@code SystemInfo.getJavaVendor()} returns the exact value
     * of the {@code java.vendor} system property when it is defined.
     */
    @Test
    public void testGetJavaVendorWhenPropertyIsSet() {
        // Arrange
        String expected = "Acme Corp. JDK";
        System.setProperty(PROP_NAME, expected);

        // Act
        String actual = SystemInfo.getJavaVendor();

        // Assert
        assertEquals("The returned vendor should match the system property value.", expected, actual);
    }

    /**
     * Verify that the method returns {@code null} when the {@code java.vendor}
     * property is not present. This is the default behaviour of
     * {@code OptionHelper.getSystemProperty(..., null)}.
     */
    @Test
    public void testGetJavaVendorWhenPropertyAbsent() {
        // Arrange
        System.clearProperty(PROP_NAME);
        assertNull("Pre‑condition: property must be absent.", System.getProperty(PROP_NAME));

        // Act
        String actual = SystemInfo.getJavaVendor();

        // Assert
        assertNull("When the property is absent the method should return null.", actual);
    }

    /**
     * Verify that an explicitly set empty string is returned unchanged.
     * This distinguishes the “empty” case from the “absent” case.
     */
    @Test
    public void testGetJavaVendorWhenPropertyIsEmptyString() {
        // Arrange
        System.setProperty(PROP_NAME, "");

        // Act
        String actual = SystemInfo.getJavaVendor();

        // Assert
        assertEquals("An empty property value should be returned as an empty string.", "", actual);
    }
}
