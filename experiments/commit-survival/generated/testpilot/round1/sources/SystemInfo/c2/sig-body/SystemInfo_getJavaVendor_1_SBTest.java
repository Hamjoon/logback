package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SystemInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemInfo_getJavaVendor_1_SBTest {

    @Test
    public void testGetJavaVendor() {
        // Preserve the original value so we don't affect other tests or the JVM.
        String original = System.getProperty("java.vendor");
        try {
            // Scenario 1: property is set – the method should return the exact value.
            System.setProperty("java.vendor", "TestVendor");
            assertEquals("TestVendor", SystemInfo.getJavaVendor());

            // Scenario 2: property is cleared – the method should return null.
            System.clearProperty("java.vendor");
            assertNull(SystemInfo.getJavaVendor());
        } finally {
            // Restore the original state.
            if (original != null) {
                System.setProperty("java.vendor", original);
            } else {
                System.clearProperty("java.vendor");
            }
        }
    }
}
