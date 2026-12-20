package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SystemInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SystemInfo#getJavaVendor()}.
 */
public class SystemInfo_getJavaVendor_1_STest {

    @Test
    public void testGetJavaVendor() {
        // Preserve the original property so we can restore it after the test
        String original = System.getProperty("java.vendor");

        // Use a distinct test value to avoid accidental matches with the real environment
        String testValue = "JUnit-Test-Vendor";

        try {
            // Set the system property to the test value
            System.setProperty("java.vendor", testValue);

            // Invoke the method under test
            String result = SystemInfo.getJavaVendor();

            // Verify that the method returns exactly the value we set
            assertEquals("SystemInfo.getJavaVendor() should return the value of the 'java.vendor' system property",
                         testValue, result);

            // Additionally, ensure the result is not null and not empty
            assertNotNull("Result should not be null", result);
            assertFalse("Result should not be empty", result.isEmpty());

            // Use a Hamcrest matcher as an extra assertion style
            assertThat("Result should match the test value", result, Matchers.is(testValue));
        } finally {
            // Restore the original property (or clear it if it was originally absent)
            if (original != null) {
                System.setProperty("java.vendor", original);
            } else {
                System.clearProperty("java.vendor");
            }
        }
    }
}
