package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link SystemInfo}.
 *
 * <p>The class under test only provides a thin wrapper around
 * {@code OptionHelper.getSystemProperty("java.vendor", null)}.  The tests therefore
 * focus on the interaction with the underlying system property.  We deliberately
 * avoid any mocking of {@code OptionHelper} – the requirement is to use real
 * objects only.</p>
 *
 * <p>Two scenarios are covered:</p>
 * <ul>
 *   <li>When the {@code java.vendor} system property is present, the method should
 *       return its value.</li>
 *   <li>When the property is absent, the method should return {@code null}.</li>
 * </ul>
 *
 * <p>Because the method is static, the tests manipulate the JVM system properties
 * directly and restore the original state after each test to avoid side‑effects
 * on other tests.</p>
 */
public class SystemInfoTest {

    /**
     * Verify that {@link SystemInfo#getJavaVendor()} returns the current value of the
     * {@code java.vendor} system property.
     */
    @Test
    public void testGetJavaVendorWhenPropertyIsSet() {
        // Preserve the original value so we can restore it later.
        final String original = System.getProperty("java.vendor");

        // Use a distinctive test value that is unlikely to be the real vendor.
        final String testValue = "JUnit-Test-Vendor";

        try {
            System.setProperty("java.vendor", testValue);
            String result = SystemInfo.getJavaVendor();
            assertEquals("The method should return the value that was set in the system properties.",
                         testValue, result);
        } finally {
            // Restore the original state of the JVM property.
            if (original != null) {
                System.setProperty("java.vendor", original);
            } else {
                System.clearProperty("java.vendor");
            }
        }
    }

    /**
     * Verify that {@link SystemInfo#getJavaVendor()} returns {@code null}
     * when the {@code java.vendor} property is not defined.
     */
    @Test
    public void testGetJavaVendorWhenPropertyIsMissing() {
        // Preserve the original value.
        final String original = System.getProperty("java.vendor");

        try {
            // Ensure the property is absent.
            System.clearProperty("java.vendor");
            String result = SystemInfo.getJavaVendor();
            assertNull("When the system property is not defined the method should return null.", result);
        } finally {
            // Restore the original state.
            if (original != null) {
                System.setProperty("java.vendor", original);
            } else {
                System.clearProperty("java.vendor");
            }
        }
    }

    /**
     * A sanity check that calling the method multiple times does not change its
     * result (idempotence).  This also ensures that no hidden state is introduced
     * inside {@code SystemInfo}.
     */
    @Test
    public void testIdempotence() {
        final String original = System.getProperty("java.vendor");
        final String testValue = "Idempotent-Vendor";

        try {
            System.setProperty("java.vendor", testValue);
            String firstCall = SystemInfo.getJavaVendor();
            String secondCall = SystemInfo.getJavaVendor();
            assertEquals("First call should equal second call", firstCall, secondCall);
            assertEquals("Both calls should equal the system property value", testValue, firstCall);
        } finally {
            // Restore original value.
            if (original != null) {
                System.setProperty("java.vendor", original);
            } else {
                System.clearProperty("java.vendor");
            }
        }
    }
}
