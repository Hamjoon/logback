package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class SystemInfoTest {

    private String originalJavaVendor;
    private SecurityManager originalSecurityManager;

    /**
     * List of public methods in {@link SystemInfo}
     *
     * <pre>
     * public static String getJavaVendor()
     * </pre>
     */

    @Before
    public void setUp() {
        // Preserve the original value of the system property and the original security manager
        originalJavaVendor = System.getProperty("java.vendor");
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void tearDown() {
        // Restore the original system property
        if (originalJavaVendor != null) {
            System.setProperty("java.vendor", originalJavaVendor);
        } else {
            System.clearProperty("java.vendor");
        }

        // Restore the original security manager
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Basic test – the method should return whatever the JVM reports as the
     * {@code java.vendor} system property.
     */
    @Test
    public void testGetJavaVendorReturnsSystemProperty() {
        // The JVM normally defines this property; we just compare the two values.
        String expected = System.getProperty("java.vendor");
        String actual = SystemInfo.getJavaVendor();
        assertEquals("SystemInfo.getJavaVendor() should return the value of the system property",
                expected, actual);
    }

    /**
     * Edge‑case 1 – when the property is explicitly set to a known value,
     * the method must return that value.
     */
    @Test
    public void testGetJavaVendorWithCustomValue() {
        System.setProperty("java.vendor", "TestVendor");
        String actual = SystemInfo.getJavaVendor();
        assertEquals("SystemInfo.getJavaVendor() should return the custom value set in the property",
                "TestVendor", actual);
    }

    /**
     * Edge‑case 2 – when the property is absent, the method should return the
     * default supplied to {@code OptionHelper.getSystemProperty}, which is {@code null}.
     */
    @Test
    public void testGetJavaVendorWhenPropertyMissing() {
        System.clearProperty("java.vendor");
        String actual = SystemInfo.getJavaVendor();
        assertNull("When the java.vendor property is not defined, getJavaVendor() should return null",
                actual);
    }

    /**
     * Edge‑case 3 – a {@link SecurityException} can be thrown while reading a
     * system property.  {@code OptionHelper.getSystemProperty} is documented to
     * swallow the exception and return the default value (null in this case).
     * This test installs a restrictive {@link SecurityManager} that throws a
     * {@code SecurityException} for any attempt to read system properties.
     */
    @Test
    public void testGetJavaVendorSecurityException() {
        // Install a SecurityManager that denies reading properties
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                if ("java.vendor".equals(key)) {
                    throw new SecurityException("Access to java.vendor is denied");
                }
            }
        });

        try {
            String actual = SystemInfo.getJavaVendor();
            // According to OptionHelper's contract, a SecurityException should result in the default (null)
            assertNull("When a SecurityException occurs, getJavaVendor() should return null", actual);
        } finally {
            // Ensure the security manager is restored even if the test fails
            System.setSecurityManager(originalSecurityManager);
        }
    }
}
