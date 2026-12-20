package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class SystemInfoTest {

    private static final String JAVA_VENDOR_KEY = "java.vendor";
    private String originalJavaVendor;

    @Before
    public void setUp() {
        // Preserve the original system property (might be null)
        originalJavaVendor = System.getProperty(JAVA_VENDOR_KEY);
    }

    @After
    public void tearDown() {
        // Restore the original value to avoid side‑effects for other tests
        if (originalJavaVendor != null) {
            System.setProperty(JAVA_VENDOR_KEY, originalJavaVendor);
        } else {
            System.clearProperty(JAVA_VENDOR_KEY);
        }
    }

    /**
     * Basic use‑case: the property is present and has a non‑empty value.
     * The method should return exactly that value.
     */
    @Test
    public void testGetJavaVendor_ReturnsExistingProperty() {
        String expected = "TestVendor Inc.";
        System.setProperty(JAVA_VENDOR_KEY, expected);

        String actual = SystemInfo.getJavaVendor();

        assertEquals("The returned java.vendor should match the system property value", expected, actual);
    }

    /**
     * Edge case: the property is not defined.
     * According to the implementation (OptionHelper.getSystemProperty(..., null))
     * the method should return {@code null}.
     */
    @Test
    public void testGetJavaVendor_PropertyMissingReturnsNull() {
        System.clearProperty(JAVA_VENDOR_KEY);

        String actual = SystemInfo.getJavaVendor();

        assertNull("When java.vendor is not set, getJavaVendor() should return null", actual);
    }

    /**
     * Edge case: the property exists but is an empty string.
     * The method should return the empty string (not null).
     */
    @Test
    public void testGetJavaVendor_EmptyStringProperty() {
        System.setProperty(JAVA_VENDOR_KEY, "");

        String actual = SystemInfo.getJavaVendor();

        assertEquals("When java.vendor is set to an empty string, the method should return the empty string",
                "", actual);
    }

    /**
     * Exception handling scenario: a SecurityManager that forbids reading the
     * system property.  {@link OptionHelper#getSystemProperty} is expected to
     * propagate the {@link SecurityException}.  The test verifies that the
     * exception is indeed thrown.
     *
     * Note: This test installs a temporary SecurityManager that denies
     * PropertyPermission for the key used.  It restores the original manager
     * afterwards to avoid affecting other tests.
     */
    @Test(expected = SecurityException.class)
    public void testGetJavaVendor_SecurityExceptionPropagation() {
        SecurityManager originalSecurityManager = System.getSecurityManager();

        // Install a restrictive SecurityManager for this test only
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything except reading the specific property
                if (perm instanceof java.util.PropertyPermission
                        && perm.getName().equals(JAVA_VENDOR_KEY)
                        && perm.getActions().contains("read")) {
                    throw new SecurityException("Access denied to java.vendor");
                }
                // Otherwise delegate to the default implementation (which permits)
            }
        });

        try {
            // This call should now throw SecurityException
            SystemInfo.getJavaVendor();
        } finally {
            // Restore the original SecurityManager so later tests run normally
            System.setSecurityManager(originalSecurityManager);
        }
    }
}
