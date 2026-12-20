package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.SystemInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link SystemInfo}.
 *
 * <p>These tests exercise the {@code getJavaVendor()} method under different
 * system property conditions. The original value of the {@code java.vendor}
 * system property is saved and restored for each test to avoid side‑effects.</p>
 */
public class SystemInfoTest {

    /**
     * Verifies that {@code SystemInfo.getJavaVendor()} returns the same value
     * as {@code System.getProperty("java.vendor")} when the property is set.
     */
    @Test
    public void testGetJavaVendorMatchesSystemProperty() {
        // Preserve original value
        String original = System.getProperty("java.vendor");

        // Use a distinct test value to avoid accidental matches with the real vendor
        String testValue = "JUnit-Test-Vendor-" + System.nanoTime();
        System.setProperty("java.vendor", testValue);
        try {
            String result = SystemInfo.getJavaVendor();
            assertEquals("SystemInfo should return the value set in System property",
                    testValue, result);
        } finally {
            // Restore original value (or clear if it was originally absent)
            if (original != null) {
                System.setProperty("java.vendor", original);
            } else {
                System.clearProperty("java.vendor");
            }
        }
    }

    /**
     * Verifies that when the {@code java.vendor} system property is not defined,
     * {@code SystemInfo.getJavaVendor()} returns {@code null}.
     */
    @Test
    public void testGetJavaVendorWhenPropertyMissingReturnsNull() {
        // Preserve original value
        String original = System.getProperty("java.vendor");

        // Ensure the property is cleared for this test
        System.clearProperty("java.vendor");
        try {
            String result = SystemInfo.getJavaVendor();
            assertNull("SystemInfo should return null when java.vendor is not defined", result);
        } finally {
            // Restore original value (or clear if it was originally absent)
            if (original != null) {
                System.setProperty("java.vendor", original);
            } else {
                System.clearProperty("java.vendor");
            }
        }
    }

    /**
     * Ensures that calling {@code getJavaVendor()} multiple times does not
     * change the result (idempotent behavior) and does not throw exceptions.
     */
    @Test
    public void testGetJavaVendorIdempotent() {
        // Preserve original value
        String original = System.getProperty("java.vendor");

        // Use a known value
        String testValue = "Idempotent-Vendor-" + System.nanoTime();
        System.setProperty("java.vendor", testValue);
        try {
            for (int i = 0; i < 5; i++) {
                String result = SystemInfo.getJavaVendor();
                assertEquals("Repeated calls should return the same vendor string", testValue, result);
            }
        } finally {
            // Restore original value
            if (original != null) {
                System.setProperty("java.vendor", original);
            } else {
                System.clearProperty("java.vendor");
            }
        }
    }

    /**
     * Demonstrates usage of Hamcrest matchers for readability.
     */
    @Test
    public void testGetJavaVendorWithHamcrest() {
        // Preserve original value
        String original = System.getProperty("java.vendor");

        String testValue = "Hamcrest-Vendor-" + System.nanoTime();
        System.setProperty("java.vendor", testValue);
        try {
            String result = SystemInfo.getJavaVendor();
            assertThat("Result should match the test value", result, Matchers.is(testValue));
        } finally {
            // Restore original value
            if (original != null) {
                System.setProperty("java.vendor", original);
            } else {
                System.clearProperty("java.vendor");
            }
        }
    }
}
