package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SystemInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SystemInfo_getJavaVendor_1_SBTest {

    @Test
    public void testGetJavaVendor() {
        // Preserve the original value so we can restore it after the test
        String original = System.getProperty("java.vendor");

        try {
            // -----------------------------------------------------------------
            // Scenario 1: the system property is defined
            // -----------------------------------------------------------------
            System.setProperty("java.vendor", "TestVendor");
            String vendor = SystemInfo.getJavaVendor();
            assertEquals("TestVendor", vendor);

            // -----------------------------------------------------------------
            // Scenario 2: the system property is removed (null)
            // -----------------------------------------------------------------
            System.clearProperty("java.vendor");
            vendor = SystemInfo.getJavaVendor();
            assertNull(vendor);
        } finally {
            // Restore the original property value (or clear it if it was null)
            if (original != null) {
                System.setProperty("java.vendor", original);
            } else {
                System.clearProperty("java.vendor");
            }
        }
    }
}
