package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SystemInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SystemInfo_getJavaVendor_1_STest {

    @Test
    public void testGetJavaVendor() {
        // Expected value is the standard system property for the Java vendor.
        String expected = System.getProperty("java.vendor");
        // Actual value returned by the method under test.
        String actual = SystemInfo.getJavaVendor();

        // Verify that the method never returns null.
        assertThat("Java vendor should not be null", actual, Matchers.notNullValue());

        // Verify that the returned value matches the system property.
        assertEquals("Java vendor should match system property", expected, actual);
    }
}
