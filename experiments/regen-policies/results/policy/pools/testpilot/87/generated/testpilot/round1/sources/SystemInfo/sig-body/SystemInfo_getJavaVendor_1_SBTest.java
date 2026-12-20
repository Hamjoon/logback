package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SystemInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemInfo_getJavaVendor_1_SBTest {

    @Test
    public void testGetJavaVendor() {
        // Obtain the expected value directly from the system property
        String expected = System.getProperty("java.vendor");
        // Call the method under test
        String actual = SystemInfo.getJavaVendor();

        // Verify that the method returns the same value as the system property
        assertEquals("SystemInfo.getJavaVendor() should return the java.vendor system property",
                     expected, actual);
        // Additionally ensure the result is not null (java.vendor is normally defined)
        assertNotNull("The java.vendor system property should not be null", actual);
    }
}
