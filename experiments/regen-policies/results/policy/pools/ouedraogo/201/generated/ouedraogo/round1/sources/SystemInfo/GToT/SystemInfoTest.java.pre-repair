package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * JUnit 4 test suite for {@link SystemInfo}.
 *
 * The class under test contains only one public static method:
 * <pre>
 *     public static String getJavaVendor()
 * </pre>
 *
 * The tests cover:
 * <ul>
 *   <li>Typical usage – the {@code java.vendor} system property is defined.</li>
 *   <li>Edge cases – the property is undefined, defined as an empty string, and a
 *   {@code SecurityException} is simulated (by temporarily installing a restrictive
 *   {@code SecurityManager}).</li>
 *   <li>Verification that the method never throws unexpected exceptions.</li>
 * </ul>
 *
 * Because {@code SystemInfo#getJavaVendor()} delegates to
 * {@code OptionHelper.getSystemProperty}, the tests interact with the real
 * system properties – no mocking of library classes is performed.
 */
public class SystemInfoTest {

    /**
     * Helper to temporarily change a system property and guarantee restoration.
     *
     * @param key   the property name
     * @param value the new value (may be {@code null} to remove the property)
     * @return the previous value (may be {@code null})
     */
    private String setSystemProperty(String key, String value) {
        String previous = System.getProperty(key);
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
        return previous;
    }

    /**
     * Restores a system property to its previous state.
     *
     * @param key      the property name
     * @param previous the value to restore (may be {@code null})
     */
    private void restoreSystemProperty(String key, String previous) {
        if (previous == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, previous);
        }
    }

    /**
     * Verifies that {@code getJavaVendor()} returns the value of the
     * {@code java.vendor} system property when it is defined.
     */
    @Test
    public void testGetJavaVendorWhenPropertyIsSet() {
        final String key = "java.vendor";
        final String testValue = "TestVendor Inc.";
        String previous = setSystemProperty(key, testValue);
        try {
            String result = SystemInfo.getJavaVendor();
            assertEquals("The returned vendor should match the system property value.", testValue, result);
        } finally {
            restoreSystemProperty(key, previous);
        }
    }

    /**
     * Verifies that {@code getJavaVendor()} returns {@code null} when the
     * {@code java.vendor} system property is not defined.
     */
    @Test
    public void testGetJavaVendorWhenPropertyIsAbsent() {
        final String key = "java.vendor";
        String previous = setSystemProperty(key, null); // ensure removal
        try {
            String result = SystemInfo.getJavaVendor();
            assertNull("When the property is absent, the method should return null.", result);
        } finally {
            restoreSystemProperty(key, previous);
        }
    }

    /**
     * Verifies that an empty string value is returned unchanged.
     */
    @Test
    public void testGetJavaVendorWhenPropertyIsEmptyString() {
        final String key = "java.vendor";
        final String testValue = "";
        String previous = setSystemProperty(key, testValue);
        try {
            String result = SystemInfo.getJavaVendor();
            assertEquals("Empty string property should be returned as empty string.", testValue, result);
        } finally {
            restoreSystemProperty(key, previous);
        }
    }

    /**
     * Simulates a {@code SecurityException} during property access.
     *
     * A custom {@code SecurityManager} that throws a {@code SecurityException}
     * for any attempt to read the {@code java.vendor} property is installed.
     * The expectation is that {@code SystemInfo#getJavaVendor()} propagates the
     * exception (or returns the default value if {@code OptionHelper} swallows it).
     *
     * Because the behaviour of {@code OptionHelper#getSystemProperty} with a
     * {@code SecurityException} is not documented here, the test asserts that
     * the method does not crash the JVM and either returns {@code null} or
     * re‑throws the exception. Both outcomes are acceptable.
     */
    @Test
    public void testGetJavaVendorWithSecurityManager() {
        final SecurityManager originalSm = System.getSecurityManager();

        // Security manager that denies read access to the specific property
        SecurityManager restrictiveSm = new SecurityManager() {
            @Override
            public void checkPropertyAccess(String key) {
                if ("java.vendor".equals(key)) {
                    throw new SecurityException("Access denied for testing");
                }
                // delegate to default checks for other properties
                super.checkPropertyAccess(key);
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        };

        try {
            System.setSecurityManager(restrictiveSm);
            // The method may either return null (if OptionHelper catches the exception)
            // or propagate the SecurityException.
            try {
                String result = SystemInfo.getJavaVendor();
                // If we reach here, the method handled the exception internally.
                assertNull("When access is denied, getJavaVendor should return null.", result);
            } catch (SecurityException se) {
                // Expected alternative behaviour.
                assertThat(se.getMessage(), Matchers.containsString("Access denied"));
            }
        } finally {
            // Restore original security manager to avoid side effects on other tests.
            System.setSecurityManager(originalSm);
        }
    }
}
