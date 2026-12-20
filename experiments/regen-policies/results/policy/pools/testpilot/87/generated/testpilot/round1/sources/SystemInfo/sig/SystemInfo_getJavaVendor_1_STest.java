package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SystemInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link SystemInfo#getJavaVendor()}.
 */
public class SystemInfo_getJavaVendor_1_STest {

    @Test
    public void testGetJavaVendor() {
        // The expected value is the value of the standard system property.
        String expected = System.getProperty("java.vendor");

        // Call the method under test.
        String actual = SystemInfo.getJavaVendor();

        // Basic sanity checks.
        assertNotNull("Java vendor should not be null", actual);
        assertEquals("Java vendor should match the system property", expected, actual);
        assertThat("Java vendor should not be an empty string", actual,
                Matchers.not(Matchers.isEmptyOrNullString()));
    }
}
