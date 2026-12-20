package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SystemInfoTest {

    private static final String PROPERTY_NAME = "java.vendor";
    private String originalValue;

    @Before
    public void setUp() {
        // Preserve the original system property so we can restore it after tests
        originalValue = System.getProperty(PROPERTY_NAME);
    }

    @After
    public void tearDown() {
        // Restore the original value (or clear it if it was not set)
        if (originalValue != null) {
            System.setProperty(PROPERTY_NAME, originalValue);
        } else {
            System.clearProperty(PROPERTY_NAME);
        }
    }

    /**
     * Verify that {@link SystemInfo#getJavaVendor()} returns the value of the
     * {@code java.vendor} system property when it is defined.
     */
    @Test
    public void testGetJavaVendorWhenPropertyIsSet() {
        // Arrange
        String expectedVendor = "TestVendor-1234";
        System.setProperty(PROPERTY_NAME, expectedVendor);

        // Act
        String actualVendor = SystemInfo.getJavaVendor();

        // Assert
        assertThat("The returned Java vendor should match the system property value",
                actualVendor, is(expectedVendor));
    }

    /**
     * Verify that {@link SystemInfo#getJavaVendor()} returns {@code null}
     * when the {@code java.vendor} system property is not defined.
     */
    @Test
    public void testGetJavaVendorWhenPropertyIsMissing() {
        // Arrange
        System.clearProperty(PROPERTY_NAME);

        // Act
        String actualVendor = SystemInfo.getJavaVendor();

        // Assert
        assertThat("When the system property is absent, the method should return null",
                actualVendor, is(nullValue()));
    }

    /**
     * Ensure that the method never throws an unexpected exception even when
     * the security manager denies access to system properties. This test
     * simulates the situation by temporarily installing a SecurityManager that
     * throws a {@link SecurityException} for property reads.
     *
     * Note: The test runs only if a SecurityManager can be set (i.e., when the
     * JVM permits it). If it cannot be set, the test is skipped.
     */
    @Test
    public void testGetJavaVendorSecurityExceptionHandling() {
        SecurityManager originalSecurityManager = System.getSecurityManager();

        // Define a minimal SecurityManager that denies property access
        SecurityManager denyingManager = new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                if (PROPERTY_NAME.equals(key)) {
                    throw new SecurityException("Access denied for property: " + key);
                }
            }
        };

        try {
            System.setSecurityManager(denyingManager);
            // Act & Assert
            // The implementation of OptionHelper.getSystemProperty catches the
            // SecurityException and returns the default value (null in this case).
            String vendor = SystemInfo.getJavaVendor();
            assertThat("When a SecurityException occurs, the method should return null",
                    vendor, is(nullValue()));
        } finally {
            // Restore original security manager to avoid side‑effects on other tests
            System.setSecurityManager(originalSecurityManager);
        }
    }
}
